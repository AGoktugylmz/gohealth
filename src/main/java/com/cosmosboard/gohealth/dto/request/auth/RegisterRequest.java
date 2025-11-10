package com.cosmosboard.gohealth.dto.request.auth;

import com.cosmosboard.gohealth.dto.annotation.DateFormat;
import com.cosmosboard.gohealth.dto.annotation.FieldMatch;
import com.cosmosboard.gohealth.dto.annotation.Password;
import com.cosmosboard.gohealth.dto.annotation.ValueOfEnum;
import com.cosmosboard.gohealth.util.AppConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
@FieldMatch(first = "password", second = "passwordConfirm", message = "{password_mismatch}")
public class RegisterRequest {
    @NotBlank(message = "{not_blank}")
    @Email(message = "{invalid_email}")
    @Size(max = 100, message = "{max_length}")
    @Schema(example = "lorem@ipsum.com", description = "Email of the user", required = true, name = "email", type = "String")
    private String email;

    @NotBlank(message = "{not_blank}")
    @Password(message = "{invalid_password}")
    @Schema(example = "P@sswd123.", description = "Password of the user", required = true, name = "password", type = "String")
    private String password;

    @NotBlank(message = "{not_blank}")
    @Schema(example = "P@sswd123.", description = "Password for confirmation", required = true, name = "passwordConfirm", type = "String")
    private String passwordConfirm;

    @Size(max = 50, message = "{max_length}")
    @Schema(example = "Dr.", description = "Title of the user", name = "title", type = "String")
    private String title;

    @NotBlank(message = "{not_blank}")
    @Size(max = 50, message = "{max_length}")
    @Schema(example = "John", description = "Name of the user", required = true, name = "name", type = "String")
    private String name;

    @NotBlank(message = "{not_blank}")
    @Size(max = 50, message = "{max_length}")
    @Schema(example = "DOE", description = "Lastname of the user", required = true, name = "lastName", type = "String")
    private String lastName;

    @NotBlank(message = "{not_blank}")
    @ValueOfEnum(enumClass = AppConstants.GenderEnum.class)
    @Schema(example = "MALE", description = "Gender of the user", required = true, name = "gender", type = "String",
        allowableValues = {"MALE", "FEMALE", "OTHER"})
    private String gender;

    @DateFormat(message = "{invalid_date}")
    @Schema(example = "2022-01-01", description = "Birth date of the user", required = true, name = "birthDate", type = "String")
    private String birthDate;
}