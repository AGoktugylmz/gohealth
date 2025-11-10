package com.cosmosboard.gohealth.entity.specification.criteria;

import com.cosmosboard.gohealth.util.AppConstants;
import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public final class DemandCriteria implements Serializable {
    private String userId;

    private List<String> categoryIds;

    private List<String> addressIds;

    private LocalDateTime beginDate;

    private LocalDateTime endDate;

    private List<AppConstants.DemandStatusEnum> statuses;

    private LocalDateTime createdAtStart;

    private LocalDateTime createdAtEnd;

    private String q;

    private List<String> locationIds;
}