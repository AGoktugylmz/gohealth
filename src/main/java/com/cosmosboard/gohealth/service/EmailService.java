package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.entity.UserInvite;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;
import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.util.List;

@Service
@Slf4j
public class EmailService {
    private static final String NAME = "name";

    private static final String LAST_NAME = "lastName";

    private static final String URL = "url";

    private static final String STATUS = "status";

    private final String appName;

    private final String appUrl;

    private final String frontendUrl;

    private final String senderAddress;

    private final MessageSourceService messageSourceService;

    private final JavaMailSender mailSender;

    private final SpringTemplateEngine templateEngine;

    /**
     * Email service constructor.
     *
     * @param appName              String name of the application name
     * @param appUrl               String url of the application url
     * @param frontendUrl          String url of the frontend url
     * @param senderAddress        String email address of the sender
     * @param messageSourceService MessageSourceService
     * @param mailSender           JavaMailSender
     * @param templateEngine       SpringTemplateEngine
     */
    public EmailService(
        @Value("${spring.application.name}") String appName,
        @Value("${app.url}") String appUrl,
        @Value("${app.frontend-url}") String frontendUrl,
        @Value("${spring.mail.username}") String senderAddress,
        MessageSourceService messageSourceService,
        JavaMailSender mailSender,
        SpringTemplateEngine templateEngine
    ) {
        this.appName = appName;
        this.appUrl = appUrl;
        this.frontendUrl = frontendUrl;
        this.senderAddress = senderAddress;
        this.messageSourceService = messageSourceService;
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * Send user email activation link.
     *
     * @param user User
     */
    public void sendUserEmailActivation(User user) {
        try {
            log.info(String.format("[EmailService] Sending activation e-mail: %s - %s - %s",
                user.getId(), user.getEmail(), user.getEmailActivationToken().getToken()));

            String url = String.format("%s/auth/activate-email/%s", frontendUrl,
                user.getEmailActivationToken().getToken());

            final Context ctx = createContext();
            ctx.setVariable(NAME, user.getName());
            ctx.setVariable(LAST_NAME, user.getLastName());
            ctx.setVariable("fullName", user.getFullName());
            ctx.setVariable(URL, url);

            String subject = messageSourceService.get("email_activation");
            send(new InternetAddress(senderAddress, appName), new InternetAddress(user.getEmail(), user.getName()),
                subject, templateEngine.process("mail/user-email-activation", ctx));

            log.info(String.format("[EmailService] Sent activation e-mail: %s - %s", user.getId(), user.getEmail()));
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error(String.format("[EmailService] Failed to send activation e-mail: %s", e.getMessage()));
        }
    }

    /**
     * Send user email invitation link.
     * @param user User
     */
    public void sendUserInvitation(User user, UserInvite userInvite) {
        try {
            log.info("[EmailService] Sending invitation e-mail from: {}, to:{}", user.getId(), userInvite.getUserTo());

            String url = String.format("%s/auth/accept-invitation/%s", frontendUrl, userInvite.getId());

            final Context ctx = createContext();
            ctx.setVariable(NAME, user.getName());
            ctx.setVariable(LAST_NAME, user.getLastName());
            ctx.setVariable("fullName", user.getFullName());
            ctx.setVariable(URL, url);

            String subject = messageSourceService.get("you_are_invited_a_company");
            send(new InternetAddress(senderAddress, appName), new InternetAddress(user.getEmail(), user.getName()),
                    subject, templateEngine.process("mail/user-company-invitation.html", ctx));

            log.info("[EmailService] Sent invitation e-mail: from {} to {}", user.getId(), userInvite.getUserTo());
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send invitation e-mail: {}", e.getMessage());
        }
    }

    /**
     * Send demand status notification email.
     * @param demand Demand
     */
    public void sendDemandConfirmEmail(Demand demand) {
        try {
            log.info("[EmailService] Sending demand {} e-mail for demand ID: {}", demand.getStatus(), demand.getId());

            User user = demand.getUser();

            final Context ctx = createContext();
            ctx.setVariable(NAME, user.getName());
            ctx.setVariable(LAST_NAME, user.getLastName());
            ctx.setVariable("demandId", demand.getId());
            ctx.setVariable(STATUS, demand.getStatus());

            String subject = messageSourceService.get("demand is " + demand.getStatus().name());
            String content = templateEngine.process("mail/demand-status-notification.html", ctx);

            send(new InternetAddress(senderAddress, appName), new InternetAddress(user.getEmail(), user.getName()),
                    subject, content);

            log.info("[EmailService] Sent demand {} e-mail for demand ID: {}", demand.getStatus(), demand.getId());
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send demand {} e-mail: {}", demand.getStatus(), e.getMessage());
        }
    }

    /**
     * Send offer accepted notification email.
     * @param offer Offer
     */
    public void sendOfferAcceptedEmail(Offer offer) {
        try {
            log.info("[EmailService] Sending offer accepted e-mail for offer ID: {}", offer.getId());

            Company company = offer.getCompany();
            List<User> owners = company.getEmployees().stream()
                    .filter(Employee::isOwner)
                    .map(Employee::getUser)
                    .toList();

            for (User owner : owners) {
                final Context ctx = createContext();
                ctx.setVariable(NAME, owner.getName());
                ctx.setVariable(LAST_NAME, owner.getLastName());
                ctx.setVariable("offerId", offer.getId());
                ctx.setVariable(STATUS, offer.getStatus());

                String subject = messageSourceService.get("offer_accepted_email_subject");
                String content = templateEngine.process("mail/offer-accepted.html", ctx);

                send(new InternetAddress(senderAddress, appName), new InternetAddress(owner.getEmail(), owner.getName()),
                        subject, content);
            }

            log.info("[EmailService] Sent offer accepted e-mails for offer ID: {}", offer.getId());
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send offer accepted e-mails: {}", e.getMessage());
        }
    }

    /**
     * Send offer Rejected notification email.
     * @param offer Offer
     */
    public void sendOfferRejectedEmail(Offer offer) {
        try {
            log.info("[EmailService] Sending offer rejected e-mail for offer ID: {}", offer.getId());

            Company company = offer.getCompany();
            List<User> owners = company.getEmployees().stream()
                    .filter(Employee::isOwner)
                    .map(Employee::getUser)
                    .toList();

            for (User owner : owners) {
                final Context ctx = createContext();
                ctx.setVariable(NAME, owner.getName());
                ctx.setVariable(LAST_NAME, owner.getLastName());
                ctx.setVariable("offerId", offer.getId());
                ctx.setVariable(STATUS, offer.getStatus());

                String subject = messageSourceService.get("offer_rejected_email_subject");
                String content = templateEngine.process("mail/offer-rejected.html", ctx);

                send(new InternetAddress(senderAddress, appName), new InternetAddress(owner.getEmail(), owner.getName()),
                        subject, content);
            }

            log.info("[EmailService] Sent offer rejected e-mails for offer ID: {}", offer.getId());
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send offer rejected e-mails: {}", e.getMessage());
        }
    }

    /**
     * Send reset password email.
     * @param user User
     * @param token String
     */
    public void sendResetPasswordEmail(User user, String token) {
        try {
            log.info("[EmailService] Sending password reset email to: {}", user.getEmail());
            String url = String.format("%s/auth/change-password/%s", frontendUrl, token);

            final Context ctx = createContext();
            ctx.setVariable(NAME, user.getName());
            ctx.setVariable(LAST_NAME, user.getLastName());
            ctx.setVariable(URL, url);

            String subject = messageSourceService.get("password_change");
            send(new InternetAddress(senderAddress, appName), new InternetAddress(user.getEmail()), subject,
                    templateEngine.process("mail/reset-password", ctx));

            log.info("[EmailService] Sent password reset email to: {}", user.getEmail());
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send password reset email: {}", e.getMessage());
        }
    }

    /**
     * Send change password success email.
     * @param user User
     */
    public void sendChangePasswordSuccess(User user) {
        try {
            log.info("[EmailService] Sending change password successfully e-mail for user ID: {}", user.getId());

            final Context ctx = createContext();
            ctx.setVariable(NAME, user.getName());
            ctx.setVariable(LAST_NAME, user.getLastName());

            String subject = messageSourceService.get("password_changed_success");
            String content = templateEngine.process("mail/password-changed-success.html", ctx);

            send(new InternetAddress(senderAddress, appName), new InternetAddress(user.getEmail(), user.getName()),
                    subject, content);
            log.info("[EmailService] Sent change password successfully  e-mail for user ID: {}", user.getId());
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send demand accepted e-mail: {}", e.getMessage());
        }
    }

    /**
     * Sends demand creation notifications email.
     *
     * @param demand Demand
     * @param companiesInSameCityAndCategory List of companies in the same city and category.
     */
    public void sendDemandCreatedNotificationToRelatedCompanies(Demand demand, List<Company> companiesInSameCityAndCategory) {
        try {
            log.info("[EmailService] Sending demand create notification for company e-mails for demand ID: {}", demand.getId());

            for (Company company : companiesInSameCityAndCategory) {
                List<Employee> companyEmployees = company.getEmployees();
                User companyOwner = findCompanyOwner(companyEmployees);

                if (companyOwner != null) {
                    final Context ctx = createContext();
                    ctx.setVariable(NAME, companyOwner.getName());
                    ctx.setVariable("demandId", demand.getId());

                    String subject = messageSourceService.get("demand_created");
                    String content = templateEngine.process("mail/demand-created-notification.html", ctx);

                    send(new InternetAddress(senderAddress, appName),
                            new InternetAddress(companyOwner.getEmail(), companyOwner.getName()), subject, content);

                    log.info("[EmailService] Sent demand confirmation e-mail for demand ID: {} to company owner: {}",
                            demand.getId(), companyOwner.getId());
                }
            }
        } catch (UnsupportedEncodingException | MessagingException e) {
            log.error("[EmailService] Failed to send demand confirmation e-mails: {}", e.getMessage());
        }
    }

    /**
     * Finds and returns the owner of the company among the list of employees.
     *
     * @param employees List of employees
     * @return           User, or null if not found
     */
    private User findCompanyOwner(List<Employee> employees) {
        for (Employee employee : employees) {
            if (employee.isOwner()) {
                return employee.getUser();
            }
        }
        return null;
    }

    /**
     * Create context for template engine.
     *
     * @return Context
     */
    private Context createContext() {
        final Context context = new Context(LocaleContextHolder.getLocale());
        context.setVariable("SENDER_ADDRESS", senderAddress);
        context.setVariable("APP_NAME", appName);
        context.setVariable("APP_URL", appUrl);
        context.setVariable("FRONTEND_URL", frontendUrl);
        return context;
    }

    /**
     * Send an e-mail to the specified address.
     *
     * @param from    Address who sent
     * @param to      Address who receive
     * @param subject String subject
     * @param text    String message
     * @throws MessagingException when sending fails
     */
    private void send(InternetAddress from, InternetAddress to, String subject, String text) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
        mimeMessageHelper.setFrom(from);
        mimeMessageHelper.setTo(to);
        mimeMessageHelper.setSubject(subject);
        mimeMessageHelper.setText(text, true);
        mailSender.send(mimeMessage);
    }
}
