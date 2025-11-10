package com.cosmosboard.gohealth.dto.response.category;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class CategoryResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(example = "Enjeksiyon", description = "Category name", name = "name", type = "String")
    private String name;

    @Schema(example = "enjeksiyon", description = "Category slug", name = "slug", type = "String")
    private String slug;

    @Schema(example = "Lorem Ipsum dolor sit amet etc.", description = "Category description", name = "description",
        type = "String")
    private String description;

    @Schema(example = "Lorem Ipsum dolor sit amet etc.", description = "Category content", name = "content",
        type = "String")
    private String content;

    @Schema(example = "true", description = "Is category active?", name = "isActive", type = "String")
    private Boolean isActive;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of city creation", nullable = true,
        name = "createdAt", type = "LocalDateTime")
    private LocalDateTime createdAt;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of city update", nullable = true,
        name = "updatedAt", type = "LocalDateTime")
    private LocalDateTime updatedAt;

    public static CategoryResponse convert(Category category) {
        return CategoryResponse.builder()
            .id(category.getId())
            .name(category.getName())
            .slug(category.getSlug())
            .description(category.getDescription())
            .content(category.getContent())
            .isActive(category.getIsActive())
            .createdAt(category.getCreatedAt())
            .updatedAt(category.getUpdatedAt())
            .build();
    }

    public static CategoryResponse convert(Category category, Boolean isRelation) {
        CategoryResponse response = convert(category);

        if (isRelation) {
            response.setContent(null);
            response.setCreatedAt(null);
            response.setUpdatedAt(null);
        }

        return response;
    }

    public static CategoryResponse convertForList(Category category) {
        CategoryResponse response = convert(category);
        response.setContent(null);

        return response;
    }
}
