package com.cosmosboard.gohealth.dto.response.user;

import com.cosmosboard.gohealth.dto.response.PaginationResponse;
import org.springframework.data.domain.Page;
import java.util.List;

public class UsersPaginationResponse extends PaginationResponse<UserResponse> {
    public UsersPaginationResponse(Page<?> pageModel, List<UserResponse> items) {
        super(pageModel, items);
    }
}
