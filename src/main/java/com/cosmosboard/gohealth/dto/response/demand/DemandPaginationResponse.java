package com.cosmosboard.gohealth.dto.response.demand;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class DemandPaginationResponse extends PaginationResponse<DemandResponse> {
    public DemandPaginationResponse(Page<?> pageModel, List<DemandResponse> items) {
        super(pageModel, items);
    }
}
