package com.cosmosboard.gohealth.dto.response.city;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class CitiesPaginationResponse extends PaginationResponse<CityResponse> {
    public CitiesPaginationResponse(Page<?> pageModel, List<CityResponse> items) {
        super(pageModel, items);
    }
}
