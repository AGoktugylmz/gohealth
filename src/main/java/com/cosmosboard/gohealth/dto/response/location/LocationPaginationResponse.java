package com.cosmosboard.gohealth.dto.response.location;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class LocationPaginationResponse extends PaginationResponse<LocationResponse> {
    public LocationPaginationResponse(Page<?> pageModel, List<LocationResponse> items) {
        super(pageModel, items);
    }
}
