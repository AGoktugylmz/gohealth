package com.cosmosboard.gohealth.dto.response.district;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class DistrictsPaginationResponse extends PaginationResponse<DistrictResponse> {
    public DistrictsPaginationResponse(Page<?> pageModel, List<DistrictResponse> items) {
        super(pageModel, items);
    }
}
