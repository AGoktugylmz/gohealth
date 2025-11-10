package com.cosmosboard.gohealth.dto.response.user;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import com.cosmosboard.gohealth.dto.response.address.AddressResponse;
import com.cosmosboard.gohealth.dto.response.company.CompanyResponse;
import com.cosmosboard.gohealth.entity.User;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class UserResponse extends BaseResponse {
    @Schema(example = "f49877c3-bea9-4b7b-8028-6054eee2f357", description = "UUID", name = "id", type = "String")
    private String id;

    @Schema(example = "lorem@ipsum.com", description = "Email of the user", name = "email", type = "String")
    private String email;

    @Schema(example = "Dr.", description = "Title of the user", name = "name", type = "String", nullable = true)
    private String title;

    @Schema(example = "John", description = "Name of the user", name = "name", type = "String")
    private String name;

    @Schema(example = "DOE", description = "Lastname of the user", name = "lastName", type = "String")
    private String lastName;

    @Schema(example = "MALE", description = "Gender of the user", name = "gender", type = "String")
    private String gender;

    @Schema(example = "+905321234567", description = "GSM of the user", name = "gsm", type = "String", nullable = true)
    private String gsm;

    @Schema(example = "2022-01-01", description = "Birth date of the user", name = "birthDate", type = "LocalDate",
            nullable = true)
    private LocalDate birthDate;

    @Schema(example = "lorem.jpg", description = "Avatar of the user", name = "avatar", type = "String",
            nullable = true)
    private String avatar;

    @ArraySchema(schema = @Schema(example = "USER", description = "role of the user", required = true, name = "roles",
            type = "String"))
    private List<String> roles;

    @Schema(example = "2022-09-29T22:42:14", description = "Date time field of email activation",
            name = "emailActivatedAt", type = "LocalDateTime", nullable = true)
    private LocalDateTime emailActivatedAt;

    @Schema(example = "2022-09-29T22:42:14", description = "Date time field of email activation",
            name = "emailActivatedAt", type = "LocalDateTime", nullable = true)
    private LocalDateTime gsmActivatedAt;

    @Schema(example = "2022-09-29T22:42:14", description = "Date time field of user blocked",
            name = "blockedAt", type = "LocalDateTime", nullable = true)
    private LocalDateTime blockedAt;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of user creation", name = "createdAt",
            type = "LocalDateTime")
    private LocalDateTime createdAt;

    @Schema(example = "2022-09-29T22:37:31", description = "Date time field of user update", name = "updatedAt",
            type = "LocalDateTime")
    private LocalDateTime updatedAt;

    @ArraySchema(schema = @Schema(description = "Addresses of the user", name = "companies", type = "AddressResponse"))
    private List<AddressResponse> addresses;

    @ArraySchema(schema = @Schema(description = "companies of the user", name = "companies", type = "UserCompanyResponse"))
    private List<UserCompanyResponse> companies;

    public static UserResponse convert(User user) {
        return convert(user, true);
    }


    public static UserResponse convert(User user, boolean showCompany) {
        if (user == null) {
            return null;
        }
        UserResponse build = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .title(user.getTitle())
                .name(user.getName())
                .lastName(user.getLastName())
                .gsm(user.getGsm())
                .gender(user.getGender().name())
                .birthDate(user.getBirthDate())
                .avatar(user.getAvatar())
                .roles(user.getRoles().stream().map(role -> role.getName().name()).toList())
                .emailActivatedAt(user.getEmailActivatedAt())
                .gsmActivatedAt(user.getGsmActivatedAt())
                .blockedAt(user.getBlockedAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .addresses(user.getAddresses().stream().map(a -> AddressResponse.convert(a, false)).toList())
                .build();
        if (showCompany) {
            List<UserCompanyResponse> companies = user.getEmployees().stream()
                    .map(e -> {
                        CompanyResponse company = CompanyResponse.convert(e.getCompany());
                        return UserCompanyResponse.convert(company, e.isOwner());
                    })
                    .toList();
            build.setCompanies(companies);
        }
        return build;
    }

    public static UserResponse convertUpdated(User user) {
        if (user == null) return null;
        UserResponse convert = convert(user, true);
        convert.setTitle(null);
        convert.setGsm(null);
        convert.setGender(null);
        convert.setBirthDate(null);
        convert.setAvatar(null);
        convert.setRoles(null);
        convert.setEmailActivatedAt(null);
        convert.setGsmActivatedAt(null);
        convert.setUpdatedAt(null);
        convert.setBlockedAt(null);
        convert.setCreatedAt(null);
        convert.setCompanies(null);
        return convert;
    }
}
