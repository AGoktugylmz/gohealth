package com.cosmosboard.gohealth.dto.response.address;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class AddressesPaginationResponse extends PaginationResponse<AddressResponse> {
    public AddressesPaginationResponse(Page<?> pageModel, List<AddressResponse> items) {
        super(pageModel, items);
    }
}
