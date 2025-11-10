package com.cosmosboard.gohealth.factory;

import com.cosmosboard.gohealth.dto.request.address.CreateAddressRequest;
import com.cosmosboard.gohealth.dto.request.address.UpdateAddressRequest;
import com.cosmosboard.gohealth.dto.request.auth.LoginRequest;
import com.cosmosboard.gohealth.dto.request.auth.RefreshRequest;
import com.cosmosboard.gohealth.dto.request.auth.RegisterRequest;
import com.cosmosboard.gohealth.dto.request.auth.ResendActivationEmailRequest;
import com.cosmosboard.gohealth.dto.request.category.CreateCategoryRequest;
import com.cosmosboard.gohealth.dto.request.category.UpdateCategoryRequest;
import com.cosmosboard.gohealth.dto.request.city.CreateCityRequest;
import com.cosmosboard.gohealth.dto.request.city.UpdateCityRequest;
import com.cosmosboard.gohealth.dto.request.company.CompanyOperationRequest;
import com.cosmosboard.gohealth.dto.request.company.CreateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.company.UpdateCompanyRequest;
import com.cosmosboard.gohealth.dto.request.demand.ConfirmDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.CreateDemandRequest;
import com.cosmosboard.gohealth.dto.request.demand.UpdateDemandRequest;
import com.cosmosboard.gohealth.dto.request.district.CreateDistrictRequest;
import com.cosmosboard.gohealth.dto.request.district.UpdateDistrictRequest;
import com.cosmosboard.gohealth.dto.request.location.CreateLocationRequest;
import com.cosmosboard.gohealth.dto.request.location.UpdateLocationRequest;
import com.cosmosboard.gohealth.dto.request.offer.AssignOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.CancelOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.ConfirmOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.CreateOfferRequest;
import com.cosmosboard.gohealth.dto.request.offer.UpdateOfferRequest;
import com.cosmosboard.gohealth.dto.request.user.ActivateGsmRequest;
import com.cosmosboard.gohealth.dto.request.user.ChangePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.CreateUserRequest;
import com.cosmosboard.gohealth.dto.request.user.ResetPasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateAvatarRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdatePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateProfileRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateUserRequest;
import com.cosmosboard.gohealth.dto.response.offer.OfferResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatisticsResponse;
import com.cosmosboard.gohealth.dto.response.offer.OfferStatusInfo;
import com.cosmosboard.gohealth.dto.websocket.WebsocketIdentifier;
import com.cosmosboard.gohealth.dto.websocket.WsRequestBody;
import com.cosmosboard.gohealth.entity.Address;
import com.cosmosboard.gohealth.entity.Category;
import com.cosmosboard.gohealth.entity.City;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.District;
import com.cosmosboard.gohealth.entity.EmailActivationToken;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.GsmActivationToken;
import com.cosmosboard.gohealth.entity.Location;
import com.cosmosboard.gohealth.entity.Message;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.PasswordResetToken;
import com.cosmosboard.gohealth.entity.Role;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.UserInvite;
import org.instancio.Instancio;
import org.instancio.Select;
import org.springframework.mail.javamail.JavaMailSender;


import java.util.List;

public class Factory {
    public static UserInvite createUserInvite () {
        return Instancio.create(UserInvite.class);
    }

    public static Offer createOffer () {
        return Instancio.create(Offer.class);
    }

    public static OfferResponse createOfferResponse () {
        return Instancio.create(OfferResponse.class);
    }
    public static Company createCompany () {
        return Instancio.create(Company.class);
    }

    public static Demand createDemand () {
        return Instancio.of(Demand.class)
                .set(Select.field(Demand::getOffers), List.of(createOffer()))
                .create();
    }

    public static User createUser () {
        return  Instancio.create(User.class);
    }

    public static Location createLocation () {
        return Instancio.create(Location.class);
    }

    public static Address createAddress () {
        return Instancio.create(Address.class);
    }
    public static Category createCategory () {
        return Instancio.create(Category.class);
    }

    public static City createCity () {
        return Instancio.create(City.class);
    }
    public static District createDistrict () {
        return Instancio.create(District.class);
    }

    public static Role createRole () {
        return Instancio.create(Role.class);
    }

    public static Employee createEmployee () {
        return Instancio.create(Employee.class);
    }

    public static Message createMessage () {
        return Instancio.create(Message.class);
    }

    public static UpdateDemandRequest createUpdateDemandRequest () {
        return Instancio.create(UpdateDemandRequest.class);
    }

    public static UpdateOfferRequest createUpdateOfferRequest () {
        return Instancio.create(UpdateOfferRequest.class);
    }

    public static UpdateLocationRequest createUpdateLocationRequest () {
        return Instancio.create(UpdateLocationRequest.class);
    }

    public static ConfirmOfferRequest createConfirmOfferRequest () {
        return Instancio.create(ConfirmOfferRequest.class);
    }

    public static ConfirmDemandRequest createConfirmDemandRequest () {
        return Instancio.create(ConfirmDemandRequest.class);
    }

    public static CreateLocationRequest createCreateLocationRequest () {
        return Instancio.create(CreateLocationRequest.class);
    }

    public static CreateOfferRequest createCreateOfferRequest () {
        return Instancio.create(CreateOfferRequest.class);
    }

    public static CreateCityRequest createCreateCityRequest () {
        return Instancio.create(CreateCityRequest.class);
    }

    public static CreateUserRequest createCreateUserRequest () {
        return Instancio.create(CreateUserRequest.class);
    }

    public static CreateCompanyRequest createCreateCompanyRequest () {
        return Instancio.create(CreateCompanyRequest.class);
    }

    public static CreateCategoryRequest createCreateCategoryRequest () {
        return Instancio.create(CreateCategoryRequest.class);
    }

    public static CreateDistrictRequest createCreateDistrictRequest () {
        return Instancio.create(CreateDistrictRequest.class);
    }

    public static CreateAddressRequest createCreateAddressRequest () {
        return Instancio.create(CreateAddressRequest.class);
    }

    public static CreateDemandRequest createCreateDemandRequest () {
        return Instancio.create(CreateDemandRequest.class);
    }

    public static UpdateCategoryRequest createUpdateCategoryRequest () {
        return Instancio.create(UpdateCategoryRequest.class);
    }

    public static AssignOfferRequest createAssignOfferRequest () {
        return Instancio.create(AssignOfferRequest.class);
    }

    public static CompanyOperationRequest createCompanyOperationRequest () {
        return Instancio.create(CompanyOperationRequest.class);
    }

    public static UpdateCityRequest createUpdateCityRequest () {
        return Instancio.create(UpdateCityRequest.class);
    }

    public static UpdateDistrictRequest createUpdateDistrictRequest () {
        return Instancio.create(UpdateDistrictRequest.class);
    }

    public static UpdateCompanyRequest createUpdateCompanyRequest () {
        return Instancio.create(UpdateCompanyRequest.class);
    }

    public static CancelOfferRequest createCancelOfferRequest () {
        return Instancio.create(CancelOfferRequest.class);
    }

    public static UpdateAddressRequest createUpdateAddressRequest () {
        return Instancio.create(UpdateAddressRequest.class);
    }

    public static UpdateUserRequest createUpdateUserRequest () {
        return Instancio.create(UpdateUserRequest.class);
    }

    public static UpdateAvatarRequest createUpdateAvatarRequest () {
        return Instancio.create(UpdateAvatarRequest.class);
    }

    public static UpdateProfileRequest createUpdateProfileRequest () {
        return Instancio.create(UpdateProfileRequest.class);
    }

    public static UpdatePasswordRequest createUpdatePasswordRequest () {
        return Instancio.create(UpdatePasswordRequest.class);
    }

    public static ResetPasswordRequest createResetPasswordRequest () {
        return Instancio.create(ResetPasswordRequest.class);
    }

    public static ChangePasswordRequest createChangePasswordRequest () {
        return Instancio.create(ChangePasswordRequest.class);
    }

    public static ActivateGsmRequest createActivateGsmRequest () {
        return Instancio.create(ActivateGsmRequest.class);
    }

    public static EmailActivationToken createEmailActivationToken () {
        return Instancio.create(EmailActivationToken.class);
    }

    public static LoginRequest createLoginRequest () {
        return Instancio.create(LoginRequest.class);
    }

    public static RefreshRequest createRefreshRequest () {
        return Instancio.create(RefreshRequest.class);
    }

    public static RegisterRequest createRegisterRequest () {
        return Instancio.create(RegisterRequest.class);
    }

    public static ResendActivationEmailRequest createResendActivationEmailRequest () {
        return Instancio.create(ResendActivationEmailRequest.class);
    }

    public static OfferStatisticsResponse createOfferStatisticsResponse () {
        return Instancio.create(OfferStatisticsResponse.class);
    }

    public static OfferStatusInfo createOfferStatusInfo() {
        return Instancio.create(OfferStatusInfo.class);
    }

    public static GsmActivationToken createGsmActivationToken() {
        return Instancio.create(GsmActivationToken.class);
    }

    public static PasswordResetToken createPasswordResetToken() {
        return Instancio.create(PasswordResetToken.class);
    }

    public static WebsocketIdentifier createWebsocketIdentifier() {
        return Instancio.create(WebsocketIdentifier.class);
    }

    public static WsRequestBody createWsRequestBody() {
        return Instancio.create(WsRequestBody.class);
    }

    public static JavaMailSender createJavaMailSender() {
        return Instancio.create(JavaMailSender.class);
    }
}
