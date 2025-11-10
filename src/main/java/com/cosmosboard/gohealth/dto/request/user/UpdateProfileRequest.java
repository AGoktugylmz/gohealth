package com.cosmosboard.gohealth.dto.request.user;

import com.cosmosboard.gohealth.dto.annotation.DateFormat;
import com.cosmosboard.gohealth.dto.annotation.ValueOfEnum;
import com.cosmosboard.gohealth.util.AppConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.Email;
import javax.validation.constraints.Size;

@Getter
@Setter
public class UpdateProfileRequest {
    @Email(message = "{invalid_email}")
    @Size(min = 1, max = 100, message = "{min_max_length}")
    @Schema(example = "lorem@ipsum.com", description = "Email of the user", required = true, name = "email",
        type = "String")
    private String email;

    @Size(max = 13, message = "{max_length}")
    @Schema(example = "+905321234567", description = "GSM of the user", required = true, name = "gsm",
        type = "String")
    private String gsm;

    @Size(max = 50, message = "{max_length}")
    @Schema(example = "Dr.", description = "Title of the user", name = "title", type = "String")
    private String title;

    @Size(min = 1, max = 50, message = "{min_max_length}")
    @Schema(example = "John", description = "Name of the user", required = true, name = "name", type = "String")
    private String name;

    @Size(min = 1, max = 50, message = "{max_length}")
    @Schema(example = "DOE", description = "Lastname of the user", required = true, name = "lastName", type = "String")
    private String lastName;

    @ValueOfEnum(enumClass = AppConstants.GenderEnum.class, message = "{invalid_value}")
    @Schema(example = "MALE", description = "Gender of the user", required = true, name = "gender", type = "String",
        allowableValues = {"MALE", "FEMALE", "OTHER"})
    private String gender;

    @DateFormat(message = "{invalid_date}")
    @Schema(example = "2022-01-01", description = "Birth date of the user", required = true, name = "birthDate",
        type = "String")
    private String birthDate;
}
