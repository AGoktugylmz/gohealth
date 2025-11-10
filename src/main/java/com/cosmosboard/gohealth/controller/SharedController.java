package com.cosmosboard.gohealth.controller;

import com.cosmosboard.gohealth.dto.response.category.CategoryResponse;
import com.cosmosboard.gohealth.dto.response.city.CityResponse;
import com.cosmosboard.gohealth.dto.response.district.DistrictResponse;
import com.cosmosboard.gohealth.service.CategoryService;
import com.cosmosboard.gohealth.service.CityService;
import com.cosmosboard.gohealth.service.DistrictService;
import com.cosmosboard.gohealth.util.AppConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Shared", description = "Shared API")
@RequestMapping("/v1/shared")
public class SharedController extends BaseController {
    private final CityService cityService;

    private final DistrictService districtService;

    private final CategoryService categoryService;

    @GetMapping("/cities")
    @Operation(summary = "Cities Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = CityResponse.class)))),
    })
    public List<CityResponse> getCities() {
        return cityService.findAll().stream().map(CityResponse::convert).toList();
    }

    @GetMapping("/cities/{id}/districts")
    @Operation(summary = "Districts of City Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = DistrictResponse.class)))),
    })
    public List<DistrictResponse> getDistricts(@PathVariable final String id) {
        return districtService.findAll(id).stream()
            .map(district -> DistrictResponse.convert(district, true)).toList();
    }

    @GetMapping("/categories")
    @Operation(summary = "Categories Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)))),
    })
    public List<CategoryResponse> getCategories() {
        return categoryService.findAll(true).stream()
            .map(CategoryResponse::convertForList).toList();
    }

    @GetMapping("/categories/{idOrSlug}")
    @Operation(summary = "Category Endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = CategoryResponse.class)))),
    })
    public CategoryResponse showCategory(
        @Parameter(description = "Category Id", required = true) @PathVariable final String idOrSlug
    ) {
        return CategoryResponse.convert(categoryService.findOneByIdOrSlug(idOrSlug));
    }

    @GetMapping("/enums")
    @Operation(summary = "Enums endpoint", responses = {
        @ApiResponse(responseCode = "200", description = "successful operation",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = Map.class)))),
    })
    public Map<String, Object> getEnums(){
        Map<String, Object> map= new HashMap<>();
        map.put("EntitySortEnum", AppConstants.EntitySortEnum.values());
        map.put("RoleEnum", AppConstants.RoleEnum.values());
        map.put("DemandStatusEnum", AppConstants.DemandStatusEnum.values());
        map.put("OfferStatusEnum", AppConstants.OfferStatusEnum.values());
        map.put("OfferConversationStatusEnum", AppConstants.OfferConversationStatusEnum.values());
        map.put("NotificationTypeEnum", AppConstants.NotificationTypeEnum.values());
        map.put("NotificationStatusEnum", AppConstants.NotificationStatusEnum.values());
        map.put("CompanyStatusEnum", AppConstants.CompanyStatusEnum.values());
        map.put("CompanyOperationEnum", AppConstants.CompanyOperationEnum.values());
        return map;
    }

}
