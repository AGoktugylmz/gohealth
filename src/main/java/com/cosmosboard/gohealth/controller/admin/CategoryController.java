package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import com.cosmosboard.gohealth.dto.request.category.CreateCategoryRequest;
import com.cosmosboard.gohealth.dto.request.category.UpdateCategoryRequest;
import com.cosmosboard.gohealth.dto.response.category.CategoriesPaginationResponse;
import com.cosmosboard.gohealth.dto.response.category.CategoryResponse;
import com.cosmosboard.gohealth.dto.response.ErrorResponse;
import com.cosmosboard.gohealth.dto.response.SuccessResponse;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.specification.criteria.CategoryCriteria;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.service.CategoryService;
import com.cosmosboard.gohealth.service.MessageSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.constraints.Pattern;
import java.util.Arrays;
import java.util.stream.Collectors;

@RestController("AdminCategoryController")
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/v1/admin/categories")
@Tag(name = "Admin - Categories", description = "Admin - Categories API")
@Validated
@SecurityRequirement(name = "bearerAuth")
public class CategoryController extends BaseController {
    private final String[] SORT_COLUMNS = new String[]{"id", "name", "description", "sort", "createdAt", "updatedAt"};

    private final CategoryService categoryService;

    private final MessageSourceService messageSourceService;

    @GetMapping
    @Operation(summary = "Category List Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Cities List",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = CategoriesPaginationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true)))
    })
    public CategoriesPaginationResponse list(
        @Parameter(name = "isActive", description = "Is active?", example = "true")
        @RequestParam(required = false) final Boolean isActive,
        @Parameter(name = "q", description = "Search keyword", example = "lorem")
        @RequestParam(required = false) final String q,
        @Parameter(name = "page", description = "Page number", example = "1")
        @RequestParam(defaultValue = "1", required = false) final Integer page,
        @Parameter(name = "size", description = "Page size", example = "20")
        @RequestParam(defaultValue = "${spring.data.web.pageable.default-page-size}", required = false) final Integer size,
        @Parameter(name = "sortBy", description = "Sort by column", example = "createdAt")
        @RequestParam(defaultValue = "sort", required = false) final String sortBy,
        @Parameter(name = "sort", description = "Sort direction", schema = @Schema(type = "string",
            allowableValues = {"asc", "desc"}))
        @RequestParam(defaultValue = "asc", required = false) @Pattern(regexp = "asc|desc") final String sort
    ) {
        if (sortBy != null && !Arrays.asList(SORT_COLUMNS).contains(sortBy)) {
            String message = messageSourceService.get("invalid_sort_column");
            log.error(message);
            throw new BadRequestException(message);
        }

        Page<Category> categories = categoryService.findAll(CategoryCriteria.builder().isActive(isActive).q(q).build(),
            PaginationCriteria.builder().page(page).size(size).sortBy(sortBy).sort(sort).columns(SORT_COLUMNS).build());

        return new CategoriesPaginationResponse(categories, categories.stream()
            .map(CategoryResponse::convertForList).collect(Collectors.toList()));
    }

    @PatchMapping("/{id}/{type}")
    @Operation(summary = "Category Sort Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Category Sort",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = SuccessResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad Request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public SuccessResponse sort(
        @Parameter(description = "Category Id", required = true)
        @PathVariable final String id,
        @Parameter(description = "Sort Type", required = true, schema = @Schema(type = "string", allowableValues = {"up", "down"}))
        @PathVariable final String type
    ) {
        categoryService.sort(id, type);
        return SuccessResponse.builder().message(messageSourceService.get("category_sort_updated"))
            .build();
    }

    @PostMapping
    @Operation(summary = "Create Category Endpoint", responses = {
        @ApiResponse(responseCode = "201", description = "Create Category",
            content = @Content(schema = @Schema(hidden = true)),
            headers = @Header(name = "Location", description = "Location of created city",
                schema = @Schema(type = "string"))),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<CategoryResponse> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to category create", required = true)
        @RequestBody @Validated final CreateCategoryRequest request
    ) {
        Category category = categoryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoryResponse.convert(category, false));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Show Category Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Show Category",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CategoryResponse show(
        @Parameter(name = "id", description = "Category ID", required = true)
        @PathVariable("id") final String id
    ) {
        return CategoryResponse.convert(categoryService.findOneById(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Category Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "Update Category",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))),
        @ApiResponse(responseCode = "400", description = "Bad request",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "422", description = "Validation Failed",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CategoryResponse update(
        @Parameter(name = "id", description = "Category ID", required = true)
        @PathVariable("id") final String id,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request body to category update", required = true)
        @RequestBody @Validated final UpdateCategoryRequest request
    ) {
        return CategoryResponse.convert(categoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Category Endpoint", responses = {
        @ApiResponse(responseCode = "204", description = "Delete Category",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "401", description = "Full authentication is required to access this resource",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "403", description = "Access denied",
            content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Not Found",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> delete(
        @Parameter(name = "id", description = "Category ID", required = true)
        @PathVariable("id") final String id
    ) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
