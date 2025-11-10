package com.cosmosboard.gohealth.dto.response.category;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class CategoriesPaginationResponse extends PaginationResponse<CategoryResponse> {
    public CategoriesPaginationResponse(Page<?> pageModel, List<CategoryResponse> items) {
        super(pageModel, items);
    }
}
