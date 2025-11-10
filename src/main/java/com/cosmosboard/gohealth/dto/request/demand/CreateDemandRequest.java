package com.cosmosboard.gohealth.dto.request.demand;

import com.cosmosboard.gohealth.dto.annotation.DateFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import static com.cosmosboard.gohealth.util.AppConstants.DATE_TIME_FORMAT;

@Getter
@Setter
public class CreateDemandRequest {
    @NotBlank(message = "{not_blank}")
    @Schema(example = "515c1ceb-5dbe-4257-964f-539e9d30b7f2", description = "Category id", name = "categoryId",
        type = "String")
    private String categoryId;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "d26b284d-c7e7-4308-90e7-59e1395b7af4", description = "Address id", name = "addressId",
        type = "String")
    private String addressId;

    @NotBlank(message = "{not_blank}")
    @Size(min = 3, max = 50, message = "{min_max_length}")
    @Schema(example = "Lorem", description = "Title of the demand", name = "name", title = "String")
    private String title;

    @NotBlank(message = "{not_blank}")
    @Size(min = 20, message = "{min_value}")
    @Schema(example = "Lorem", description = "Content of the demand", name = "content", title = "String")
    private String content;

    @NotBlank(message = "{not_blank}")
    @DateFormat(format = DATE_TIME_FORMAT, message = "{invalid_date}")
    @Schema(example = "2022-01-01 19:30:00", description = "Begin date of the demand", required = true, name = "beginDate",
        type = "String")
    private String beginDate;

    @NotBlank(message = "{not_blank}")
    @DateFormat(format = DATE_TIME_FORMAT, message = "{invalid_date}")
    @Schema(example = "2022-01-01 20:30:00", description = "End date of the demand", required = true, name = "endDate",
        type = "String")
    private String endDate;
}
