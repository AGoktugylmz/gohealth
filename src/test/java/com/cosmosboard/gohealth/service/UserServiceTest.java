package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.auth.RegisterRequest;
import com.cosmosboard.gohealth.dto.request.user.ChangePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.CreateUserRequest;
import com.cosmosboard.gohealth.dto.request.user.ResetPasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdatePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateProfileRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateUserRequest;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.PasswordResetToken;
import com.cosmosboard.gohealth.entity.Role;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.repository.PasswordResetTokenRepository;
import com.cosmosboard.gohealth.repository.UserRepository;
import com.cosmosboard.gohealth.security.JwtUserDetails;
import com.cosmosboard.gohealth.service.storage.StorageService;
import com.cosmosboard.gohealth.service.storage.StorageThumbnailService;
import com.cosmosboard.gohealth.util.AppConstants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for UserService")
public class UserServiceTest {
    @InjectMocks
    private UserService userService;

    @Mock private UserRepository userRepository;

    @Mock private MessageSourceService messageSourceService;

    @Mock private Authentication authentication;

    @Mock private SecurityContext securityContext;

    @Mock private PasswordEncoder passwordEncoder;

    @Mock private RoleService roleService;

    @Mock private CompanyService companyService;

    @Mock private EmailActivationTokenService emailActivationTokenService;

    @Mock private ApplicationEventPublisher eventPublisher;

    @Mock private GsmActivationTokenService gsmActivationTokenService;

    @Mock private StorageService storageService;

    @Mock private EmailService emailService;

    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock private  StorageThumbnailService storageThumbnailService;

    public static final String PICTURES_PATH = "pictures";

    public static final String AVATARS_PATH = String.format("%s/avatars", PICTURES_PATH);

    @Nested
    @DisplayName("Test class for loadUserByUsername scenarios")
    class LoadUserByUsernameTest {
        @Test
        void givenString_whenLoadUserByUsername_thenAssertBody() {
            // Given
            String validUsername = "test";
            User mockUser = Factory.createUser();

            when(userRepository.findByEmail(validUsername)).thenReturn(Optional.of(mockUser));

            // When
            UserDetails userDetails = userService.loadUserByUsername(validUsername);

            // Then
            assertEquals(mockUser.getEmail(), userDetails.getUsername());
        }
    }

    @Nested
    @DisplayName("Test class for loadUserById scenarios")
    class LoadUserByIdTest {
        @Test
        void givenString_whenLoadUserById_thenAssertBody() {
            // Given
            String validUserId = "validUserId";
            User mockUser = Factory.createUser();
            mockUser.setId(validUserId);

            when(userRepository.findById(validUserId)).thenReturn(Optional.of(mockUser));

            // When
            UserDetails userDetails = userService.loadUserById(validUserId);

            // Then
            assertNotNull(userDetails);
            assertEquals(mockUser.getId(), ((JwtUserDetails) userDetails).getId());
        }
    }

    @Nested
    @DisplayName("Test class for getAuthentication scenarios")
    class GetAuthenticationTest {
        @Test
        void given_whenGetAuthentication_thenAssertBody() {
            // Given
            when(securityContext.getAuthentication()).thenReturn(authentication);
            SecurityContextHolder.setContext(securityContext);

            // When
            Authentication authentication = userService.getAuthentication();

            // Then
            assertNotNull(authentication);
        }
    }

    @Nested
    @DisplayName("Test class for getUser scenarios")
    //TODO:jwtUserDetails mocklama sorunu burda ve bir kaç testde alıyorum
        //GetUserTest ve GetPrincipalTest yazılacak
    class GetUserTest {
        @Test
        void given_whenGetUser_thenAssertBody() {
        }
    }

    @Nested
    @DisplayName("Test class for getPrincipal scenarios")
    class GetPrincipalTest {
        @Test
        void givenAuthentication_whenGetPrincipal_thenAssertBody() {

        }
    }

    @Nested
    @DisplayName("Test class for count scenarios")
    class CountTest {
        @Test
        void given_whenCount_thenAssertBody() {
            // Given
            long expectedUserCount = 5;
            when(userRepository.count()).thenReturn(expectedUserCount);

            // When
            long actualUserCount = userService.count();

            // Then
            assertEquals(expectedUserCount, actualUserCount);
        }
    }

    @Nested
    @DisplayName("Test class for findAll scenarios")
    class FindAllTest {
        @Test
        void givenUserCriteriaAndPaginationCriteria_whenFindAll_thenAssertBody() {
        }
    }

    @Nested
    @DisplayName("Test class for findOneById scenarios")
    class FindOneByIdTest {
        @Test
        void givenId_whenFindOneById_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

            // When
            User result = userService.findOneById(user.getId());

            // Then
            assertNotNull(result);
            assertEquals(user.getId(), result.getId());
            assertEquals(user.getName(), result.getName());
            verify(userRepository, times(1)).findById(user.getId());
        }

        @Test
        void givenId_whenFindOneById_thenThrowNotFoundException() {
            // Given
            String userId = "nonexistentUser";
            when(userRepository.findById(userId)).thenReturn(Optional.empty());
            when(messageSourceService.get("user_not_found")).thenReturn("Test");

            // When, Then
            NotFoundException exception = assertThrows(NotFoundException.class, () -> {
                userService.findOneById(userId);
            });

            assertEquals("Test", exception.getMessage());
            verify(userRepository, times(1)).findById(userId);
        }

    }

    @Nested
    @DisplayName("Test class for findOneByEmail scenarios")
    class FindOneByEmailTest {
        @Test
        void givenEmail_whenFindOneByEmail_thenAssertBody() {
            // Given
            User mockUser = Factory.createUser();
            when(userRepository.findByEmail(mockUser.getEmail())).thenReturn(Optional.of(mockUser));

            // When
            User resultUser = userService.findOneByEmail(mockUser.getEmail());

            // Then
            assertEquals(mockUser, resultUser);
        }

        @Test
        void givenEmail_whenFindOneByEmail_thenThrowNotFoundException() {
            // Given
            String nonexistentEmail = "nonexistent@example.com";

            when(userRepository.findByEmail(nonexistentEmail)).thenReturn(Optional.empty());
            when(messageSourceService.get("user_not_found")).thenReturn("Test");

            // When, Then
            NotFoundException exception = assertThrows(NotFoundException.class, () -> {
                userService.findOneByEmail(nonexistentEmail);
            });

            assertEquals("Test", exception.getMessage());
        }

    }

    @Nested
    @DisplayName("Test class for existsByEmail scenarios")
    class ExistsByEmailTest {
        @Test
        void givenEmail_whenExistsByEmail_thenAssertTrue() {
            // Given
            String email = "test@example.com";
            when(userRepository.existsByEmail(email)).thenReturn(true);

            // When
            boolean exists = userService.existsByEmail(email);

            // Then
            assertTrue(exists);
        }

        @Test
        void givenEmail_whenExistsByEmail_thenAssertFalse() {
        // Given
        String email = "nonexistent@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(false);

        // When
        boolean exists = userService.existsByEmail(email);

        // Then
        assertFalse(exists);
    }
    }

    @Nested
    @DisplayName("Test class for create scenarios")
    class CreateTest {
        @Test
        void givenCreateUserRequest_whenCreate_thenAssertBody() {
            // Given
            CreateUserRequest createUserRequest = Factory.createCreateUserRequest();
            createUserRequest.setEmail("test@example.com");
            createUserRequest.setPassword("password");
            createUserRequest.setTitle("Mr.");
            createUserRequest.setName("John");
            createUserRequest.setLastName("Doe");
            createUserRequest.setGender("MALE");
            createUserRequest.setBirthDate("1990-01-01");
            createUserRequest.setRoles(List.of("USER"));
            createUserRequest.setIsEmailActivated(true);
            createUserRequest.setIsGsmActivated(true);
            createUserRequest.setIsBlocked(true);
            User expectedUser = Factory.createUser();

            when(passwordEncoder.encode(createUserRequest.getPassword())).thenReturn("encodedPassword");
            when(roleService.findOneByName(AppConstants.RoleEnum.USER)).thenReturn(Factory.createRole());
            when(userRepository.save(any(User.class))).thenReturn(expectedUser);

            // When
            User createdUser = userService.create(createUserRequest);

            // Then
            assertNotNull(createdUser);
            verify(passwordEncoder, times(1)).encode(createUserRequest.getPassword());
            verify(roleService, times(1)).findOneByName(AppConstants.RoleEnum.USER);
            verify(userRepository, times(1)).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("Test class for register scenarios")
    class RegisterTest {
        @Test
        void givenRegisterRequest_whenRegister_thenAssertBody() {
            // Given
            RegisterRequest registerRequest = Factory.createRegisterRequest();
            registerRequest.setEmail("test@example.com");
            registerRequest.setGender("MALE");
            registerRequest.setBirthDate("1990-01-01");

            User savedUser = Factory.createUser();
            savedUser.setEmail(registerRequest.getEmail());
            savedUser.setGender(AppConstants.GenderEnum.valueOf(registerRequest.getGender()));
            savedUser.setBirthDate(LocalDate.parse(registerRequest.getBirthDate()));
            savedUser.setName(registerRequest.getName());
            savedUser.setLastName(registerRequest.getLastName());

            Role userRole = Factory.createRole();
            userRole.setName(AppConstants.RoleEnum.USER);

            when(roleService.findOneByName(AppConstants.RoleEnum.USER)).thenReturn(userRole);
            when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

            when(userRepository.save(any(User.class))).thenReturn(savedUser);

            // When
            User registeredUser = userService.register(registerRequest);

            // Then
            assertNotNull(registeredUser);
            assertEquals(registerRequest.getEmail(), registeredUser.getEmail());
            assertEquals(registerRequest.getName(), registeredUser.getName());
            assertEquals(registerRequest.getLastName(), registeredUser.getLastName());
        }

    }

    @Nested
    @DisplayName("Test class for createEmployee scenarios")
    class CreateEmployeeTest {
        @Test
        void  givenRegisterRequestAndListRole_whenCreateEmployee_thenAssertBody() {
            // Given
            RegisterRequest registerRequest = Factory.createRegisterRequest();
            List<Role> roles = List.of(Factory.createRole());
            registerRequest.setGender("MALE");
            registerRequest.setBirthDate("1990-01-01");

            User expectedUser = Factory.createUser();
            expectedUser.setEmail(registerRequest.getEmail());

            when(userRepository.save(any(User.class))).thenReturn(expectedUser);

            // When
            User createdUser = userService.createEmployee(registerRequest, roles);

            // Then
            assertNotNull(createdUser);
            assertEquals(registerRequest.getEmail(), createdUser.getEmail());
        }
    }

    @Nested
    @DisplayName("Test class for resendEmailActivationByEmail scenarios")
    class ResendEmailActivationByEmailTest {
        @Test
        void  givenEmail_whenResendEmailActivationByEmail_thenNotFoundException() {
            // Given
            String invalidEmail = "invalid@example.com";

            when(userRepository.findByEmail(invalidEmail)).thenReturn(java.util.Optional.empty());

            // When, Then
            assertThrows(NotFoundException.class, () -> userService.resendEmailActivationByEmail(invalidEmail));
        }

        @Test
        void  givenEmail_whenResendEmailActivationByEmail_thenBadRequestException() {
            // Given
            String activatedEmail = "activated@example.com";
            User user = Factory.createUser();
            user.setEmail(activatedEmail);
            user.setEmailActivatedAt(LocalDateTime.now()); // Simulate an already activated email

            when(userRepository.findByEmail(activatedEmail)).thenReturn(java.util.Optional.of(user));

            // When, Then
            assertThrows(BadRequestException.class, () -> userService.resendEmailActivationByEmail(activatedEmail));
        }

        @Test
        void  givenEmail_whenResendEmailActivationByEmail_thenAssertBody() {
            // Given
            String validEmail = "test@example.com";
            User user = new User();
            user.setEmail(validEmail);

            when(userRepository.findByEmail(validEmail)).thenReturn(java.util.Optional.of(user));

            // When
            assertDoesNotThrow(() -> userService.resendEmailActivationByEmail(validEmail));

        }
    }

    @Nested
    @DisplayName("Test class for resendEmailActivationById scenarios")
    class ResendEmailActivationByIdTest {
        @Test
        void  givenId_whenResendEmailActivationById_thenNotFoundException() {
            // Given
            String invalidId = "TestId";

            when(userRepository.findById(invalidId)).thenReturn(java.util.Optional.empty());

            // When, Then
            assertThrows(NotFoundException.class, () -> userService.resendEmailActivationById(invalidId));
        }

        @Test
        void  givenId_whenResendEmailActivationById_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            user.setEmailActivatedAt(LocalDateTime.now());

            when(userRepository.findById(user.getId())).thenReturn(java.util.Optional.of(user));

            // When, Then
            assertThrows(BadRequestException.class, () -> userService.resendEmailActivationById(user.getId()));
        }

        @Test
        void  givenId_whenResendEmailActivationById_thenAssertBody() {
            // Given
            String validUserId = "12345";
            User user = new User();
            user.setId(validUserId);

            when(userRepository.findById(validUserId)).thenReturn(java.util.Optional.of(user));

            // When
            assertDoesNotThrow(() -> userService.resendEmailActivationById(validUserId));


        }
    }

    @Nested
    @DisplayName("Test class for resendGsmActivationById scenarios")
    class ResendGsmActivationByIdTest {
        @Test
        void  givenId_whenResendGsmActivationById_thenNotFoundException() {
            // Given
            String invalidId = "TestId";

            when(userRepository.findById(invalidId)).thenReturn(java.util.Optional.empty());

            // When, Then
            assertThrows(NotFoundException.class, () -> userService.resendGsmActivationById(invalidId));
        }

        @Test
        void  givenId_whenResendGsmActivationById_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            user.setEmailActivatedAt(LocalDateTime.now());

            when(userRepository.findById(user.getId())).thenReturn(java.util.Optional.of(user));

            // When, Then
            assertThrows(BadRequestException.class, () -> userService.resendGsmActivationById(user.getId()));
        }

        @Test
        void  givenId_whenResendGsmActivationById_thenAssertBody() {
            // Given
            String validUserId = "12345";
            User user = new User();
            user.setId(validUserId);

            when(userRepository.findById(validUserId)).thenReturn(java.util.Optional.of(user));

            // When
            assertDoesNotThrow(() -> userService.resendGsmActivationById(validUserId));
        }
    }

    @Nested
    @DisplayName("Test class for activateEmail scenarios")
    class ActivateEmailTest {
        @Test
        void givenToken_whenActivateEmail_thenAssertBody() {
            // Given
            String validToken = "validToken";
            User user = Factory.createUser();

            when(emailActivationTokenService.getUserByToken(validToken)).thenReturn(user);

            // When
            userService.activateEmail(validToken);

            // Then
            assertNotNull(user.getEmailActivatedAt());
            verify(userRepository, times(1)).save(user);
            verify(emailActivationTokenService, times(1)).deleteByUserId(user.getId());
        }

    }

    @Nested
    @DisplayName("Test class for activateGsm scenarios")
    class ActivateGsmTest {
        @Test
        void givenUserIdAndToken_whenActivateGsm_thenAssertBody() {
            // Given
            String validUserId = "validUserId";
            String validToken = "validToken";
            User user = Factory.createUser();

            when(gsmActivationTokenService.getUserByUserIdAndToken(validUserId, validToken)).thenReturn(user);

            // When
            userService.activateGsm(validUserId, validToken);

            // Then
            assertNotNull(user.getGsmActivatedAt());
            verify(userRepository, times(1)).save(user);
            verify(gsmActivationTokenService, times(1)).deleteByUserId(user.getId());
        }

    }

    @Nested
    @DisplayName("Test class for updateProfile scenarios")
    class UpdateProfileTest {
        @Test
        void givenIdAndUpdateProfileRequest_whenUpdateProfile_thenAssertBody() {
            // Given
            String userId = "validUserId";
            UpdateProfileRequest request = Factory.createUpdateProfileRequest();
            request.setEmail("newemail@example.com");
            request.setGsm("");
            request.setTitle("");
            request.setName("John");
            request.setLastName("Doe");
            request.setGender("MALE");
            request.setBirthDate("1990-01-01");

            User existingUser = Factory.createUser();
            when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
            when(userRepository.existsByEmailAndIdNot(request.getEmail(), userId)).thenReturn(false);

            // When
            User updatedUser = userService.updateProfile(userId, request);

            // Then
            assertEquals(request.getEmail(), updatedUser.getEmail());
            assertEquals(request.getGsm(), updatedUser.getGsm());
            assertEquals(request.getTitle(), updatedUser.getTitle());
            assertEquals(request.getName(), updatedUser.getName());
            assertEquals(request.getLastName(), updatedUser.getLastName());
            assertEquals(AppConstants.GenderEnum.MALE, updatedUser.getGender());
            assertEquals(LocalDate.parse(request.getBirthDate()), updatedUser.getBirthDate());
            assertNull(updatedUser.getEmailActivatedAt());
            assertNull(updatedUser.getGsmActivatedAt());
        }

        @Test
        void givenIdAndUpdateProfileRequest_whenUpdateProfile_thenBadRequestException() {
            // Given
            String userId = "validUserId";
            UpdateProfileRequest request = Factory.createUpdateProfileRequest();
            request.setEmail("Email");

            User existingUser = Factory.createUser();
            when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
            when(userRepository.existsByEmailAndIdNot(request.getEmail(), userId)).thenReturn(true);

            // When, Then
            assertThrows(BadRequestException.class, () -> userService.updateProfile(userId, request));
        }
    }

    @Nested
    @DisplayName("Test class for updateAvatar scenarios")
    class UpdateAvatarTest {
        @Test
        void givenIdAndUpdateAvatarRequest_whenUpdateAvatar_thenAssertBody() {
            //TODO: yazılacak
        }
    }

    @Nested
    @DisplayName("Test class for deleteAvatar scenarios")
    class DeleteAvatarTest {
        @Test
        void givenId_whenDeleteAvatar_thenAssertBody() {
            // Given
            String userId = "validUserId";
            User existingUser = Factory.createUser();
            existingUser.setId(userId);
            existingUser.setAvatar("oldAvatar.jpg");

            // When
            when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
            userService.deleteAvatar(userId);

            // Then
            assertNull(existingUser.getAvatar());
            verify(storageService, times(1)).delete(Paths.get(AVATARS_PATH, "oldAvatar.jpg").toString());
        }

        @Test
        void givenId_whenDeleteAvatar_thenNotFoundException() {
            //TODO:Exceptionları yazılacak
        }
    }

    @Nested
    @DisplayName("Test class for update scenarios")
    class UpdateTest {
        @Test
        void givenIdAndUpdateUserRequest_whenUpdate_thenAssertBody() {
            // Given
            String userId = "validUserId";
            UpdateUserRequest request = Factory.createUpdateUserRequest();
            request.setEmail("newemail@example.com");
            request.setGsm("");
            request.setTitle("");
            request.setName("John");
            request.setLastName("Doe");
            request.setGender("MALE");
            request.setBirthDate("1990-01-01");
            request.setIsEmailActivated(true);
            request.setIsGsmActivated(true);
            request.setIsBlocked(true);
            List<String> roles = List.of("ADMIN", "USER");
            request.setRoles(roles);

            User existingUser = Factory.createUser();
            existingUser.setId(userId);
            existingUser.setEmail("oldemail@example.com");
            existingUser.setGsm("9876543210");
            existingUser.setTitle("Ms.");
            existingUser.setName("Alice");
            existingUser.setLastName("Smith");
            existingUser.setGender(AppConstants.GenderEnum.FEMALE);
            existingUser.setBirthDate(LocalDate.of(1985, 5, 15));
            existingUser.setEmailActivatedAt(LocalDateTime.of(2022, 1, 1, 0, 0));
            existingUser.setGsmActivatedAt(LocalDateTime.of(2022, 2, 1, 0, 0));
            existingUser.setBlockedAt(LocalDateTime.of(2022, 3, 1, 0, 0));


            when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
            when(userRepository.existsByEmailAndIdNot(request.getEmail(), userId)).thenReturn(false);

            // When
            User updatedUser = userService.update(userId, request);

            // Then
            assertEquals(request.getEmail(), updatedUser.getEmail());
            assertEquals(request.getGsm(), updatedUser.getGsm());
            assertEquals(request.getTitle(), updatedUser.getTitle());
            assertEquals(request.getName(), updatedUser.getName());
            assertEquals(request.getLastName(), updatedUser.getLastName());
            assertEquals(AppConstants.GenderEnum.MALE, updatedUser.getGender());
            assertEquals(LocalDate.parse(request.getBirthDate()), updatedUser.getBirthDate());
        }
        //TODO:Exception yazılacak
    }

    @Nested
    @DisplayName("Test class for updatePassword scenarios")
    class UpdatePasswordTest {
        @Test
        void givenIdAndUpdatePasswordRequest_whenUpdatePassword_thenAssertBody() {
            // Given
            UpdatePasswordRequest request = Factory.createUpdatePasswordRequest();

            User existingUser = Factory.createUser();
            existingUser.setPassword(passwordEncoder.encode(request.getOldPassword()));

            when(userRepository.findById(existingUser.getId())).thenReturn(Optional.of(existingUser));
            when(passwordEncoder.matches(request.getOldPassword(), existingUser.getPassword())).thenReturn(true);
            when(userRepository.save(existingUser)).thenReturn(existingUser);

            // When
            userService.updatePassword(existingUser.getId(), request);

            // Then
            assertFalse(passwordEncoder.matches(request.getPassword(), existingUser.getPassword()));
            assertTrue(passwordEncoder.matches(request.getOldPassword(), existingUser.getPassword()));
            verify(userRepository, times(1)).save(existingUser);
        }

        @Test
        void givenIdAndUpdatePasswordRequest_whenUpdatePasswordWithOldPasswordInCorrect_thenBadRequestException() {
            // Given
            UpdatePasswordRequest request = Factory.createUpdatePasswordRequest();

            User existingUser = Factory.createUser();
            existingUser.setPassword(passwordEncoder.encode("correctOldPassword"));

            when(userRepository.findById(existingUser.getId())).thenReturn(Optional.of(existingUser));
            when(passwordEncoder.matches(request.getOldPassword(), existingUser.getPassword())).thenReturn(false);
            when(messageSourceService.get("old_password_is_incorrect")).thenReturn("Old password is incorrect");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.updatePassword(existingUser.getId(), request));
            assertEquals("Old password is incorrect", exception.getMessage());
            verify(userRepository, never()).save(existingUser);
        }

        @Test
        void givenIdAndUpdatePasswordRequest_whenUpdatePasswordWithNewPasswordDifferentOldPassword_thenBadRequestException() {
            // Given
            String userId = "123";
            String oldPassword = "password123";
            String newPassword = "password123";

            UpdatePasswordRequest request = Factory.createUpdatePasswordRequest();
            request.setOldPassword(oldPassword);
            request.setPassword(newPassword);

            User existingUser = Factory.createUser();
            existingUser.setId(userId);
            existingUser.setPassword(passwordEncoder.encode(request.getOldPassword()));

            when(userRepository.findById(existingUser.getId())).thenReturn(Optional.of(existingUser));
            when(passwordEncoder.matches(request.getOldPassword(), existingUser.getPassword())).thenReturn(true);
            when(messageSourceService.get("new_password_must_be_different_from_old")).thenReturn("New password must be different from the old one");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.updatePassword(existingUser.getId(), request));
            assertEquals("New password must be different from the old one", exception.getMessage());
            verify(userRepository, never()).save(existingUser);
        }
    }

    @Nested
    @DisplayName("Test class for changePassword scenarios")
    class ChangePasswordTest {
        @Test
        void givenChangePasswordRequestAndToken_whenChangePassword_thenAssertBody() {
            // Given
            ChangePasswordRequest request = Factory.createChangePasswordRequest();
            request.setEmail("test@example.com");
            request.setPassword("newPassword");
            request.setPasswordConfirmation("newPassword");
            String token = "validToken";

            PasswordResetToken passwordResetToken = Factory.createPasswordResetToken();
            passwordResetToken.setUserId("userId");

            User user = Factory.createUser();
            user.setId("userId");
            user.setPassword("oldPassword");

            when(passwordResetTokenRepository.findByToken(token)).thenReturn(passwordResetToken);
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
            when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedNewPassword");
            when(userRepository.save(user)).thenReturn(user);

            // When
            userService.changePassword(request, token);

            // Then
            verify(passwordResetTokenRepository, times(1)).delete(passwordResetToken);
            verify(emailService, times(1)).sendChangePasswordSuccess(user);
            assertEquals("encodedNewPassword", user.getPassword());
        }

        @Test
        void givenChangePasswordRequestAndToken_whenChangePasswordWithPasswordResetTokenExpired_thenBadRequestException() {
            // Given
            String token = "expiredToken";
            ChangePasswordRequest request = Factory.createChangePasswordRequest();
            User user = Factory.createUser();
            PasswordResetToken passwordResetToken = Factory.createPasswordResetToken();

            when(passwordResetTokenRepository.findByToken(token)).thenReturn(null);
            when(messageSourceService.get("password_reset_token_expired", new String[]{token})).thenReturn("Test");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.changePassword(request, token));
            assertEquals("Test", exception.getMessage());
        }

        @Test
        void givenChangePasswordRequestAndToken_whenChangePasswordWithInvalidTokenForMail_thenBadRequestException() {
            // Given
            String token = "invalidToken";
            ChangePasswordRequest request = Factory.createChangePasswordRequest();
            User user = Factory.createUser();
            PasswordResetToken passwordResetToken = Factory.createPasswordResetToken();

            when(passwordResetTokenRepository.findByToken(token)).thenReturn(passwordResetToken);
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
            when(messageSourceService.get("invalid_token_for_mail")).thenReturn("Test");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.changePassword(request, token));
            assertEquals("Test", exception.getMessage());
        }

        @Test
        void givenChangePasswordRequestAndToken_whenChangePasswordWithPasswordMisMatch_thenBadRequestException() {
            // Given
            String token = "validToken";
            ChangePasswordRequest request = Factory.createChangePasswordRequest();

            PasswordResetToken passwordResetToken = Factory.createPasswordResetToken();
            passwordResetToken.setUserId("userId");

            User user = Factory.createUser();
            user.setId("userId");
            user.setPassword(passwordEncoder.encode("oldPassword"));

            when(passwordResetTokenRepository.findByToken(token)).thenReturn(passwordResetToken);
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
            when(messageSourceService.get("password_mismatch")).thenReturn("TEST");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.changePassword(request, token));
            assertEquals("TEST", exception.getMessage());
        }

        @Test
        void givenChangePasswordRequestAndToken_whenChangePasswordWithNewPasswordDifferentOldPassword_thenBadRequestException() {
            // Given
            ChangePasswordRequest request = Factory.createChangePasswordRequest();
            request.setEmail("test@example.com");
            request.setPassword("oldPassword");
            request.setPasswordConfirmation("oldPassword");
            String token = "validToken";

            PasswordResetToken passwordResetToken = Factory.createPasswordResetToken();
            passwordResetToken.setUserId("userId");

            User user = Factory.createUser();
            user.setId("userId");
            user.setPassword("oldPassword");

            when(passwordResetTokenRepository.findByToken(token)).thenReturn(passwordResetToken);
            when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
            when(messageSourceService.get("new_password_must_be_different_from_old"))
                    .thenReturn("TEST");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.changePassword(request, token));
            assertEquals("TEST", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Test class for assignUserToCompany scenarios")
    class AssignUserToCompanyTest {
        @Test
        void givenUserAndCompanyAndOwner_whenAssignUserToCompany_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            boolean owner = false;
            when(userRepository.save(user)).thenReturn(user);

            // When
            User result = userService.assignUserToCompany(user, company, owner);


            // Then
            assertFalse(user.getEmployees().isEmpty());
            assertTrue(user.getEmployees().stream().anyMatch(e -> e.getCompany().equals(company) && e.isOwner() == owner)); // Kullanıcı şirkette sahip mi?
            verify(userRepository, times(1)).save(user);
            assertSame(user, result);
        }

        @Test
        void givenUserAndCompanyAndOwner_whenAssignUserToCompanyWithUserAlreadyInTheCompany_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            boolean owner = false;

            user.getEmployees().add(Employee.builder().company(company).build());
            when(messageSourceService.get("user_already_in_the_company")).thenReturn("User already in the company");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.assignUserToCompany(user, company, owner));
            assertEquals("User already in the company", exception.getMessage());
            verify(userRepository, never()).save(user);
        }

        @Test
        void givenUserAndCompanyAndOwner_whenAssignUserToCompanyWithCompanyHasOwner_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            boolean owner = true;

            company.getEmployees().add(Employee.builder().isOwner(true).build());
            when(messageSourceService.get("company_has_owner")).thenReturn("TEST");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.assignUserToCompany(user, company, owner));
            assertEquals("TEST", exception.getMessage());
            verify(userRepository, never()).save(user);
        }

    }

    @Nested
    @DisplayName("Test class for unAssignUserFromCompany scenarios")
    class UnAssignUserFromCompanyTest {
        @Test
        void givenUserAndCompany_whenUnAssignUserFromCompany_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();

            Employee employee = Employee.builder().company(company).build();
            user.getEmployees().add(employee);
            when(userRepository.save(user)).thenReturn(user);

            // When
            User result = userService.unAssignUserFromCompany(user, company);

            // Then
            assertFalse(user.getEmployees().contains(employee));
            verify(userRepository, times(1)).save(user);
            assertSame(user, result);
        }

        @Test
        void givenUserAndCompany_whenUnAssignUserFromCompanyWithUserNotInTheCompany_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();

            when(messageSourceService.get("user_not_in_the_company")).thenReturn("User not in the company");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.unAssignUserFromCompany(user, company));
            assertEquals("User not in the company", exception.getMessage());
            verify(userRepository, never()).save(user);
        }
    }

    @Nested
    @DisplayName("Test class for updateUserOwnerStatus scenarios")
    class UpdateUserOwnerStatusTest {
        @Test
        void givenUserAndCompanyAndOwner_whenUpdateUserOwnerStatus_thenAssertBody() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            boolean owner = true;

            Employee employee = Factory.createEmployee();
            employee.setUser(user);
            employee.setCompany(company);
            employee.setOwner(false);
            user.getEmployees().add(employee);
            company.setEmployees(List.of(employee));

            when(userRepository.save(user)).thenReturn(user);

            // When and Then
            assertDoesNotThrow(() -> userService.updateUserOwnerStatus(user, company, owner));
            assertTrue(employee.isOwner());
            verify(userRepository, times(1)).save(user);
        }

        @Test
        void givenUserAndCompanyAndOwner_whenUpdateUserOwnerStatusWithCompanyHasOwner_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            boolean owner = true;

            company.getEmployees().add(Employee.builder().isOwner(true).build());
            when(messageSourceService.get("company_has_owner")).thenReturn("Test");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> userService.updateUserOwnerStatus(user, company, owner));

            assertEquals("Test", exception.getMessage());
            verify(userRepository, never()).save(user);
        }

        @Test
        void givenUserAndCompanyAndOwner_whenUpdateUserOwnerStatusWithUserNotInCompany_thenBadRequestException() {
            // Given
            User user = Factory.createUser();
            Company company = Factory.createCompany();
            boolean owner = false;

            when(messageSourceService.get("user_not_in_the_company")).thenReturn("Test");

            // When and Then
            BadRequestException exception = assertThrows(BadRequestException.class,
                    () -> userService.updateUserOwnerStatus(user, company, owner));
            assertEquals("Test", exception.getMessage());
            verify(userRepository, never()).save(user);
        }
    }

    @Nested
    @DisplayName("Test class for passwordReset scenarios")
    class PasswordResetTest {
        @Test
        void givenResetPasswordRequest_whenPasswordReset_thenAssertBody() {
            // Given
            String userEmail = "test@example.com";
            ResetPasswordRequest request = Factory.createResetPasswordRequest();
            request.setEmail(userEmail);

            User user = Factory.createUser();

            when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
            when(passwordResetTokenRepository.findByUserId(user.getId())).thenReturn(null);

            // When, Then
            assertDoesNotThrow(() -> userService.passwordReset(request));

            verify(passwordResetTokenRepository, times(1)).save(any(PasswordResetToken.class));
            verify(emailService, times(1)).sendResetPasswordEmail(eq(user), anyString());
        }

        @Test
        void givenResetPasswordRequest_whenPasswordReset_thenBadRequestException() {
            // Given
            String userEmail = "test@example.com";
            ResetPasswordRequest request = Factory.createResetPasswordRequest();
            request.setEmail(userEmail);

            User user = Factory.createUser();
            PasswordResetToken existingToken = Factory.createPasswordResetToken();

            when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
            when(passwordResetTokenRepository.findByUserId(user.getId())).thenReturn(existingToken);
            when(messageSourceService.get("password_reset_token_exist")).thenReturn("test");

            // When, Then
            BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.passwordReset(request));
            assertEquals("test", exception.getMessage());

            verify(passwordResetTokenRepository, never()).save(existingToken);
            verify(emailService, never()).sendResetPasswordEmail(user, "token");
        }
    }

    @Nested
    @DisplayName("Test class for deleteById scenarios")
    class DeleteByIdTest {
        @Test
        void givenId_whenDeleteById_thenAssertBody() {
            // Given
            String validUserId = "validUserId";
            User userToDelete = Factory.createUser();
            when(userRepository.findById(validUserId)).thenReturn(Optional.of(userToDelete));

            // When
            userService.delete(validUserId);

            // Then
            verify(userRepository, times(1)).delete(userToDelete);
        }
    }

    @Nested
    @DisplayName("Test class for deleteByUser scenarios")
    class DeleteByUserTest {
        @Test
        void givenId_whenDeleteByUser_thenAssertBody() {
            // Given
            User userToDelete = Factory.createUser();

            // When
            userService.delete(userToDelete);

            // Then
            verify(userRepository, times(1)).delete(userToDelete);
        }
    }
}



