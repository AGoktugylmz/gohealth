package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.request.user.ChangePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.CreateUserRequest;
import com.cosmosboard.gohealth.dto.request.user.ResetPasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateAvatarRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdatePasswordRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateProfileRequest;
import com.cosmosboard.gohealth.dto.request.user.UpdateUserRequest;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.PasswordResetToken;
import com.cosmosboard.gohealth.entity.Role;
import com.cosmosboard.gohealth.entity.specification.criteria.PaginationCriteria;
import com.cosmosboard.gohealth.entity.specification.UserFilterSpecification;
import com.cosmosboard.gohealth.entity.specification.criteria.UserCriteria;
import com.cosmosboard.gohealth.event.UserEmailActivationSendEvent;
import com.cosmosboard.gohealth.event.UserGsmActivationSendEvent;
import com.cosmosboard.gohealth.exception.BadRequestException;
import com.cosmosboard.gohealth.exception.ExpectationException;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.repository.PasswordResetTokenRepository;
import com.cosmosboard.gohealth.repository.UserRepository;
import com.cosmosboard.gohealth.dto.request.auth.RegisterRequest;
import com.cosmosboard.gohealth.security.JwtUserDetails;
import com.cosmosboard.gohealth.service.storage.StorageService;
import com.cosmosboard.gohealth.service.storage.StorageThumbnailService;
import com.cosmosboard.gohealth.util.AppConstants;
import com.cosmosboard.gohealth.util.PageRequestBuilder;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static com.cosmosboard.gohealth.util.AppConstants.AVATARS_PATH;
import static com.cosmosboard.gohealth.util.AppConstants.AVATAR_SIZE;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private static final String USER_NOT_FOUND = "user_not_found";

    private final MessageSourceService messageSourceService;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final RoleService roleService;

    private final EmailActivationTokenService emailActivationTokenService;

    private final GsmActivationTokenService gsmActivationTokenService;

    private final StorageService storageService;

    private final StorageThumbnailService storageThumbnailService;

    private final ApplicationEventPublisher eventPublisher;

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    private final EmailService emailService;

    /**
     * Load user details by username.
     * @param username String
     * @return UserDetails
     * @throws UsernameNotFoundException username not found exception.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new NotFoundException(messageSourceService.get(USER_NOT_FOUND)));
        return JwtUserDetails.create(user);
    }

    /**
     * Loads user details by ID.
     * @param id String
     * @return UserDetails
     */
    @Transactional
    public UserDetails loadUserById(String id) {
        return JwtUserDetails.create(findOneById(id));
    }

    /**
     * Get authentication.
     * @return Authentication
     */
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * Return the authenticated user.
     * @return User entity
     */
    public User getUser() {
        Authentication authentication = getAuthentication();
        if (authentication.isAuthenticated()) {
            try {
                return findOneById(getPrincipal(authentication).getId());
            } catch (ClassCastException e) {
                log.warn("[JWT] User details not found!");
            } catch (NotFoundException e) {
                log.warn("[JWT] User not found!");
            }
        }
        return null;
    }

    /**
     * Get UserDetails from security context
     * @param authentication Wrapper for security context
     * @return the Principal being authenticated or the authenticated principal after authentication.
     */
    public JwtUserDetails getPrincipal(Authentication authentication) {
        return (JwtUserDetails) authentication.getPrincipal();
    }

    /**
     * Count all users.
     * @return long
     */
    public long count() {
        return userRepository.count();
    }

    /**
     * Find all users with pagination.
     * @param userCriteria       UserCriteria
     * @param paginationCriteria PaginationCriteria
     * @return Page of user
     */
    public Page<User> findAll(UserCriteria userCriteria, PaginationCriteria paginationCriteria) {
        return userRepository.findAll(new UserFilterSpecification(userCriteria),
            PageRequestBuilder.build(paginationCriteria));
    }

    /**
     * Find a user by ID.
     * @param id String
     * @return User
     */
    public User findOneById(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get(USER_NOT_FOUND)));
    }

    /**
     * Find a user by e-mail.
     * @param email String.
     * @return User
     */
    public User findOneByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException(messageSourceService.get(USER_NOT_FOUND)));
    }

    /**
     * Checks if a user with the given email address exists in the repository.
     *
     * @param email String.
     * @return boolean.
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Create user from request.
     * @param request CreateUserRequest
     * @return User
     */
    public User create(CreateUserRequest request) {
        User user = buildUserFromRequest(request);
        user.setRoles(getRolesFromList(request.getRoles()));

        if (request.getIsEmailActivated() != null && request.getIsEmailActivated()) {
            user.setEmailActivatedAt(LocalDateTime.now());
        }

        if (request.getIsGsmActivated() != null && request.getIsGsmActivated()) {
            user.setGsmActivatedAt(LocalDateTime.now());
        }

        if (request.getIsBlocked() != null && request.getIsBlocked()) {
            user.setBlockedAt(LocalDateTime.now());
        }

        return userRepository.save(user);
    }

    /**
     * Creates a new User object based on the RegisterRequest object, associates it with the USER role, saves it to the user repository,
     * sends an email activation event, and returns the newly created User object.
     * @param request The RegisterRequest object containing the details for the new User object.
     * @return The newly created User object.
     */
    public User register(RegisterRequest request) {
        return createEmployee(request, List.of(roleService.findOneByName(AppConstants.RoleEnum.USER)));
    }

    /**
     * Creates a new User object based on the RegisterRequest object, associates it with the given roles,
     * saves it to the user repository, sends an email activation event, and returns the newly created User object.
     * @param request The RegisterRequest object containing the details for the new User object.
     * @param roles The list of Role objects to associate the new User object with.
     * @return The newly created User object.
     */
    public User createEmployee(RegisterRequest request, List<Role> roles) {
        User user = buildUserFromRequest(request);
        user.setRoles(roles);
        user = userRepository.save(user);
        emailActivationEventPublisher(user);
        return user;
    }

    /**
     * Resend e-mail activation token by e-mail.
     * @param email String
     */
    public void resendEmailActivationByEmail(String email) {
        User user = findOneByEmail(email);
        resendEmailActivation(user);
    }

    /**
     * Resend e-mail activation token by ID.
     * @param id String
     */
    public void resendEmailActivationById(String id) {
        User user = findOneById(id);
        resendEmailActivation(user);
    }

    /**
     * Resend GSM activation token by ID.
     * @param id String
     */
    public void resendGsmActivationById(String id) {
        User user = findOneById(id);
        resendGsmActivation(user);
    }

    /**
     * Activate user's email by token.
     * @param token String
     */
    public void activateEmail(String token) {
        User user = emailActivationTokenService.getUserByToken(token);
        user.setEmailActivatedAt(LocalDateTime.now());
        userRepository.save(user);
        emailActivationTokenService.deleteByUserId(user.getId());
    }

    /**
     * Activate user's GSM number.
     * @param userId String
     * @param token  String
     */
    public void activateGsm(String userId, String token) {
        User user = gsmActivationTokenService.getUserByUserIdAndToken(userId, token);
        user.setGsmActivatedAt(LocalDateTime.now());
        userRepository.save(user);
        gsmActivationTokenService.deleteByUserId(user.getId());
    }

    /**
     * Update user's profile.
     * @param id      String
     * @param request UpdateProfileRequest
     * @return User
     */
    public User updateProfile(String id, UpdateProfileRequest request) {
        User user = findOneById(id);
        boolean isEmailChanged = request.getEmail() != null && !user.getEmail().equals(request.getEmail());
        boolean isGsmChanged = (user.getGsm() != null && request.getGsm() != null &&
            !user.getGsm().equals(request.getGsm())) || (user.getGsm() == null && request.getGsm() != null);

        if (isEmailChanged) {
            if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                log.error("[User profile update] Email already exists!");
                throw new BadRequestException(messageSourceService.get("unique_email"));
            }

            user.setEmail(request.getEmail());
            user.setEmailActivatedAt(null);
        }

        if (isGsmChanged) {
            if (request.getGsm().equals("")) {
                request.setGsm(null);
            }

            user.setGsm(request.getGsm());
            user.setGsmActivatedAt(null);
        }

        if (request.getTitle() != null) {
            if (request.getTitle().equals("")) {
                request.setTitle(null);
            }

            user.setTitle(request.getTitle());
        }

        if (request.getName() != null && !request.getName().equals("")) {
            user.setName(request.getName());
        }

        if (request.getLastName() != null && !request.getLastName().equals("")) {
            user.setLastName(request.getLastName());
        }

        if (request.getGender() != null) {
            user.setGender(AppConstants.GenderEnum.valueOf(request.getGender()));
        }

        if (request.getBirthDate() != null) {
            user.setBirthDate(!request.getBirthDate().equals("") ? LocalDate.parse(request.getBirthDate()) : null);
        }

        userRepository.save(user);

        if (isEmailChanged) {
            emailActivationEventPublisher(user);
        }

        if (isGsmChanged) {
            gsmActivationEventPublisher(user);
        }

        return user;
    }

    /**
     * Update avatar by id from request.
     * @param id      String
     * @param request UpdateAvatarRequest
     * @return User
     */
    public User updateAvatar(String id, UpdateAvatarRequest request) {
        User user = findOneById(id);

        String filename = storageService.store(request.getFile(), AVATARS_PATH, true);
        String path = Paths.get(AVATARS_PATH, filename).toString();

        try {
            storageThumbnailService.make(path).resize(AVATAR_SIZE, AVATAR_SIZE).save(path);
        } catch (ExpectationException e) {
            log.warn("Error creating thumbnail: {}", e.getMessage());
        }

        deleteAvatarFromStorage(user);

        user.setAvatar(filename);
        userRepository.save(user);

        return user;
    }

    /**
     * Delete avatar from user ID.
     * @param id String
     */
    public void deleteAvatar(String id) {
        User user = findOneById(id);

        if (user.getAvatar() == null) {
            log.error("Avatar not found for user name {}", user.getName());
            throw new NotFoundException(messageSourceService.get("avatar_not_found"));
        }

        deleteAvatarFromStorage(user);

        user.setAvatar(null);
        userRepository.save(user);
    }

    /**
     * Update user by ID from request.
     * @param id      String
     * @param request UpdateUserRequest
     * @return User
     */
    public User update(String id, UpdateUserRequest request) {
        User user = findOneById(id);
        boolean isEmailChanged = request.getEmail() != null && !user.getEmail().equals(request.getEmail());
        boolean isGsmChanged = (user.getGsm() != null && request.getGsm() != null &&
            !user.getGsm().equals(request.getGsm())) || (user.getGsm() == null && request.getGsm() != null);

        if (request.getRoles() != null) {
            user.setRoles(getRolesFromList(request.getRoles()));
        }

        if (isEmailChanged) {
            if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                log.error("[User profile update] Email already exists!");
                throw new BadRequestException(messageSourceService.get("unique_email"));
            }

            user.setEmail(request.getEmail());
            user.setEmailActivatedAt(null);
        }

        if (isGsmChanged) {
            if (request.getGsm().equals("")) {
                request.setGsm(null);
            }

            user.setGsm(request.getGsm());
            user.setGsmActivatedAt(null);
        }

        if (request.getTitle() != null) {
            if (request.getTitle().equals("")) {
                request.setTitle(null);
            }

            user.setTitle(request.getTitle());
        }

        if (request.getName() != null && !request.getName().equals("")) {
            user.setName(request.getName());
        }

        if (request.getLastName() != null && !request.getLastName().equals("")) {
            user.setLastName(request.getLastName());
        }

        if (request.getGender() != null) {
            user.setGender(AppConstants.GenderEnum.valueOf(request.getGender()));
        }

        if (request.getBirthDate() != null) {
            user.setBirthDate(!request.getBirthDate().equals("") ? LocalDate.parse(request.getBirthDate()) : null);
        }

        if (request.getIsEmailActivated() != null) {
            if (request.getIsEmailActivated()) {
                user.setEmailActivatedAt(LocalDateTime.now());
            } else {
                user.setEmailActivatedAt(null);
            }
        }

        if (request.getIsGsmActivated() != null) {
            if (request.getIsGsmActivated()) {
                user.setGsmActivatedAt(LocalDateTime.now());
            } else {
                user.setGsmActivatedAt(null);
            }
        }

        if (request.getIsBlocked() != null && request.getIsBlocked()) {
            user.setBlockedAt(LocalDateTime.now());
        } else {
            user.setBlockedAt(null);
        }

        userRepository.save(user);

        return user;
    }

    /**
     * Update user password from request.
     * @param id      String
     * @param request UpdatePasswordRequest
     */
    public void updatePassword(String id, UpdatePasswordRequest request) {
        User user = findOneById(id);

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            String msg = messageSourceService.get("old_password_is_incorrect");
            log.error(msg);
            throw new BadRequestException(msg);
        }

        if (request.getOldPassword().equals(request.getPassword())) {
            String msg = messageSourceService.get("new_password_must_be_different_from_old");
            log.error(msg);
            throw new BadRequestException(msg);
        }

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    /**
     * Changes the user's password from request.
     *
     * @param request ChangePasswordRequest.
     * @param token   String.
     */
    public void changePassword(ChangePasswordRequest request, String token) {
        PasswordResetToken passwordResetToken = passwordResetTokenRepository.findByToken(token);
        if (passwordResetToken == null) {
            String msg = messageSourceService.get("password_reset_token_expired", new String[]{token});
            log.error(msg);
            throw new BadRequestException(msg);
        }
        User user = findOneByEmail(request.getEmail());
        if (!passwordResetToken.getUserId().equals(user.getId())) {
            String msg = messageSourceService.get("invalid_token_for_mail");
            log.error(msg);
            throw new BadRequestException(msg);
        }
        if (!request.getPassword().equals(request.getPasswordConfirmation())) {
            String msg = messageSourceService.get("password_mismatch");
            log.error(msg);
            throw new BadRequestException(msg);
        }
        if (user.getPassword().equals(request.getPassword())) {
            String msg = messageSourceService.get("new_password_must_be_different_from_old");
            log.error(msg);
            throw new BadRequestException(msg);
        }
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user = userRepository.save(user);
        passwordResetTokenRepository.delete(passwordResetToken);
        emailService.sendChangePasswordSuccess(user);
    }

    /**
     * Assign User to Company
     * @param user User
     * @param company Company
     * @param owner isOwner
     */
    public User assignUserToCompany(User user, Company company, boolean owner) {
        boolean isExistingOwner = company.getEmployees().stream().anyMatch(Employee::isOwner);

        if (user.getEmployees().stream().anyMatch(c -> c.getCompany().equals(company))) {
            String message = messageSourceService.get("user_already_in_the_company");
            log.error(message);
            throw new BadRequestException(message);
        }

        if (isExistingOwner && owner) {
            String message = messageSourceService.get("company_has_owner");
            log.error(message);
            throw new BadRequestException(message);
        }

        Employee employee = Employee.builder()
                .user(user)
                .company(company)
                .isOwner(owner)
                .build();
        user.getEmployees().add(employee);
        Role consultantRole = roleService.findOneByName(AppConstants.RoleEnum.CONSULTANT);
        if (!user.getRoles().contains(consultantRole)) {
            user.getRoles().add(consultantRole);
        }
        return userRepository.save(user);
    }

    /**
     * UnAssign User to Company
     * @param user User
     * @param company Company
     */
    public User unAssignUserFromCompany(User user, @NonNull Company company) {
        if (user.getEmployees().stream().noneMatch(c -> c.getCompany().equals(company))) {
            String message = messageSourceService.get("user_not_in_the_company");
            log.error(message);
            throw new BadRequestException(message);
        }

        Employee employeeToRemove = user.getEmployees().stream()
                .filter(employee -> employee.getCompany().equals(company))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("employee_not_found"));

        user.getEmployees().remove(employeeToRemove);
        if (user.getEmployees().isEmpty()) {
            Role consultantRole = roleService.findOneByName(AppConstants.RoleEnum.CONSULTANT);
            user.getRoles().remove(consultantRole);
        }
        return userRepository.save(user);
    }

    /**
     * Update Employee isOwner
     * @param user User
     * @param company Company
     * @param owner isOwner
     */
    public User updateUserOwnerStatus(User user, Company company, boolean owner) {
        boolean isExistingOwner = company.getEmployees().stream().anyMatch(Employee::isOwner);

        if (isExistingOwner && owner) {
            String message = messageSourceService.get("company_has_owner");
            log.error(message);
            throw new BadRequestException(message);
        }

        Optional<Employee> existingEmployee = user.getEmployees().stream()
                .filter(employee -> employee.getCompany().equals(company))
                .findFirst();
        if (existingEmployee.isEmpty()) {
            String message = messageSourceService.get("user_not_in_the_company");
            log.error(message);
            throw new BadRequestException(message);
        }
        Employee employee = existingEmployee.get();
        employee.setOwner(owner);
        return userRepository.save(user);
    }

    /**
     * PasswordReset user passwordReset from request.
     *
     * @param request ResetPasswordRequest.
     */
    public void passwordReset(ResetPasswordRequest request) {
        User user = findOneByEmail(request.getEmail());
        PasswordResetToken byUserId = passwordResetTokenRepository.findByUserId(user.getId());
        if (byUserId != null) {
            String message = messageSourceService.get("password_reset_token_exist");
            log.error(message);
            throw new BadRequestException(message);
        }
        String token = UUID.randomUUID().toString();
        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .token(token)
                .userId(user.getId())
                .build();
        passwordResetTokenRepository.save(passwordResetToken);
        emailService.sendResetPasswordEmail(user, token);
    }

    /**
     * Delete user by id.
     * @param id String
     */
    public void delete(String id) {
        delete(findOneById(id));
    }

    /**
     * Deletes a user from the system.
     *
     * @param user The user to be deleted.
     */
    public void delete(User user) {
        userRepository.delete(user);
    }

    /**
     * Build user object from RegisterRequest.
     * @param request RegisterRequest
     */
    private User buildUserFromRequest(RegisterRequest request) {
        return User.builder()
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .title(request.getTitle())
            .name(request.getName())
            .lastName(request.getLastName())
            .gender(AppConstants.GenderEnum.valueOf(request.getGender()))
            .birthDate(request.getBirthDate() != null ? LocalDate.parse(request.getBirthDate()) : null)
            .build();
    }

    /**
     * E-mail activation event publisher.
     * @param user User
     */
    private void emailActivationEventPublisher(User user) {
        user.setEmailActivationToken(emailActivationTokenService.create(user));
        eventPublisher.publishEvent(new UserEmailActivationSendEvent(this, user));
    }

    /**
     * GSM activation event publisher.
     * @param user User
     */
    private void gsmActivationEventPublisher(User user) {
        user.setGsmActivationToken(gsmActivationTokenService.create(user));
        eventPublisher.publishEvent(new UserGsmActivationSendEvent(this, user));
    }

    /**
     * Resend e-mail activation link.
     * @param user User
     */
    private void resendEmailActivation(User user) {
        if (user.getEmailActivatedAt() != null) {
            String msg = messageSourceService.get("this_email_already_activated");
            log.error(msg);
            throw new BadRequestException(msg);
        }

        emailActivationEventPublisher(user);
    }

    /**
     * Resend GSM activation code.
     * @param user User
     */
    private void resendGsmActivation(User user) {
        if (user.getGsmActivatedAt() != null) {
            String msg = messageSourceService.get("this_gsm_already_activated");
            log.error(msg);
            throw new BadRequestException(msg);
        }

        gsmActivationEventPublisher(user);
    }

    /**
     * Delete avatar from storage.
     * @param user User
     */
    private void deleteAvatarFromStorage(User user) {
        if (user.getAvatar() != null) {
            try {
                storageService.delete(Paths.get(AVATARS_PATH, user.getAvatar()).toString());
            } catch (Exception e) {
                log.warn("Error deleting old avatar: {}", e.getMessage());
            }
        }
    }

    /**
     * Get roles from list of string.
     * @param roles List of roles
     * @return List of roles
     */
    private List<Role> getRolesFromList(List<String> roles) {
        List<Role> roleSet = new ArrayList<>();
        for (String role : roles) {
            roleSet.add(roleService.findOneByName(AppConstants.RoleEnum.valueOf(role)));
        }
        return roleSet;
    }
}
