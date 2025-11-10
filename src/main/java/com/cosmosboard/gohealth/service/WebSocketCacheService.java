package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.response.message.MessageResponse;
import com.cosmosboard.gohealth.dto.websocket.WebsocketIdentifier;
import com.cosmosboard.gohealth.dto.websocket.WsRequestBody;
import com.cosmosboard.gohealth.entity.Company;
import com.cosmosboard.gohealth.entity.Demand;
import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.Message;
import com.cosmosboard.gohealth.entity.Offer;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketCacheService {
    private static final Map<String, WebsocketIdentifier> USER_SESSION_CACHE = new ConcurrentHashMap<>();

    private static final String USER_NOT_FOUND_MESSAGE = "User not found in db for user : {}, returning... ";

    private static final String EXCEPTION_MESSAGE = "Exception while sending message: {}";

    private final ObjectMapper objectMapper;

    private final MessageService messageService;

    private final MessageSourceService messageSourceService;

    private final UserService userService;

    private final CompanyService companyService;

    /**
     * Get all websocket session cache.
     * @return map of websocket session cache.
     */
    public Map<String, WebsocketIdentifier> getAllWebSocketSession() {
        return USER_SESSION_CACHE;
    }

    /**
     * Add websocket session cache.
     * @param data websocket session cache.
     */
    public void put(WebsocketIdentifier data) {
        USER_SESSION_CACHE.put(data.getUserId(), data);
        broadCastMessage(data.getUserId(), "login");
        broadCastAllUserList(data.getUserId());
    }

    /**
     * Get or default websocket session cache.
     * @param key key of websocket session cache.
     * @return websocket session cache.
     */
    public WebsocketIdentifier getOrDefault(String key) {
        return USER_SESSION_CACHE.getOrDefault(key, null);
    }

    /**
     * Remove websocket session cache.
     * @param key key of websocket session cache.
     */
    public void deleteSession(String key) {
        WebsocketIdentifier websocketIdentifier = getOrDefault(key);
        if (websocketIdentifier == null || websocketIdentifier.getSession() == null){
            log.error("Unable to remove the websocket session; serious error!");
            return;
        }
        USER_SESSION_CACHE.remove(key);
        broadCastMessage(websocketIdentifier.getUserId(), "logout");
    }

    /**
     * Broadcast message to all websocket session cache.
     * @param message message to broadcast.
     */
    private void broadCastMessage(String message, String type) {
        WsRequestBody wsRequestBody = new WsRequestBody();
        wsRequestBody.setContent(message);
        wsRequestBody.setDate(Instant.now().toEpochMilli());
        wsRequestBody.setType(type);
        Map<String, WebsocketIdentifier> allWebSocketSession = getAllWebSocketSession();
        for (Map.Entry<String, WebsocketIdentifier> entry : allWebSocketSession.entrySet()) {
            try {
                entry.getValue().getSession()
                        .sendMessage(new TextMessage(objectMapper.writeValueAsString(wsRequestBody)));
            } catch (Exception e) {
                log.error("Exception while broadcasting: {}", ExceptionUtils.getMessage(e));
            }
        }
    }

    /**
     * Broadcast message to specific websocket session cache.
     * @param requestBody message to send.
     */
    @Transactional
    public void sendPrivateMessage(WsRequestBody requestBody) {
        final User oneByIdFrom;
        try {
            WebsocketIdentifier userFrom = getOrDefault(requestBody.getFrom());
            oneByIdFrom = userService.findOneById(userFrom.getUserId());
        } catch (NotFoundException nfe) {
            log.error(USER_NOT_FOUND_MESSAGE, requestBody.getTo());
            return;
        }
        WebsocketIdentifier userTo = getOrDefault(requestBody.getTo());
        if (userTo == null) {
            log.error("User or Session not found in cache for user: {}, returning...", requestBody.getTo());
            return;
        }
        final User oneByIdTo;
        try {
            oneByIdTo = userService.findOneById(userTo.getUserId());
        } catch (NotFoundException nfe) {
            log.error(USER_NOT_FOUND_MESSAGE, requestBody.getTo());
            return;
        }
        boolean matchedCompany = false;
        for (Employee employee: oneByIdFrom.getEmployees()) {
            if (employee.getCompany().getEmployees().stream().anyMatch(e -> e.getUser().getId().equals(oneByIdTo.getId()))) {
                matchedCompany = true;
                break;
            }
        }
        if (!matchedCompany) {
            String message = messageSourceService.get("user_not_in_the_company");
            log.error(message);
            return;
        }
        requestBody.setType("private");
        Instant now = Instant.now();
        requestBody.setDate(now.toEpochMilli());
        String payload;
        try {
            payload = objectMapper.writeValueAsString(requestBody);
            if (userTo.getSession() != null) {
                userTo.getSession().sendMessage(new TextMessage(payload));
            }
        } catch (Exception e) {
            log.error(EXCEPTION_MESSAGE, ExceptionUtils.getMessage(e));
        }
        Message privateMessage = Message.builder().from(oneByIdFrom).type("private").to(oneByIdTo).content(requestBody.getContent()).build();
        Message messageSaved = messageService.save(privateMessage);
        if (messageSaved != null) {
            log.info("Message successfully saved in the database.");
        }else
            log.warn("An error occurred while saving the message.");
    }

    public void retrieveMessages(WsRequestBody requestBody) {
        final User oneByIdFrom;
        final WebsocketIdentifier userFrom = getOrDefault(requestBody.getFrom());
        try {
            oneByIdFrom = userService.findOneById(userFrom.getUserId());
        } catch (NotFoundException nfe) {
            log.error(USER_NOT_FOUND_MESSAGE, requestBody.getTo());
            return;
        }
        final User oneByIdTo;
        try {
            oneByIdTo = userService.findOneById(requestBody.getTo());
        } catch (NotFoundException nfe) {
            log.error(USER_NOT_FOUND_MESSAGE, requestBody.getTo());
            return;
        }
        try {
            List<Message> messages = messageService.findAllByFromAndToOrToAndFrom(oneByIdFrom, oneByIdTo, oneByIdTo, oneByIdFrom);
            if (userFrom.getSession() != null) {
                List<MessageResponse> messageResponses = messages.stream()
                        .map(message -> {
                            MessageResponse response = new MessageResponse();
                            response.setDate(message.getCreatedAt());
                            response.setContent(message.getContent());
                            if (message.getFrom().getId().equals(oneByIdFrom.getId())) {
                                response.setDirection("sent");
                            } else {
                                response.setDirection("received");
                            }
                            return response;
                        })
                        .toList();
                // TODO: pagination: future
                userFrom.getSession().sendMessage(new TextMessage(objectMapper.writeValueAsString(messageResponses)));
            } else {
                log.warn("User's session is not available");
            }
        } catch (Exception e) {
            log.error(EXCEPTION_MESSAGE, ExceptionUtils.getMessage(e));
        }
    }

    /**
     * Broadcast message to specific websocket session cache.
     * @param from from user.
     * @param payload message to send.
     */
    public void sendMessage(final String from, final String to, final String type, final String payload) {
        WebsocketIdentifier userTo = getOrDefault(to);
        if (userTo == null || userTo.getSession() == null) {
            log.error("User or Session not found in cache for user: {}, returning...", to);
            return;
        }
        WsRequestBody requestBody = new WsRequestBody();
        requestBody.setFrom(from);
        requestBody.setTo(to);
        requestBody.setDate(Instant.now().toEpochMilli());
        requestBody.setContent(payload);
        requestBody.setType(type);
        try {
            userTo.getSession().sendMessage(new TextMessage(objectMapper.writeValueAsString(requestBody)));
        } catch (IOException e) {
            log.error(EXCEPTION_MESSAGE, ExceptionUtils.getMessage(e));
        }
    }

    /**
     * Send a notification to employees of a specific company.
     * @param offer of the offer.
     */
    public void sendNotificationToEmployees(Offer offer) {
        String notificationContent = "OfferId :" + offer.getId() + " has been accepted.";
        Company company = offer.getCompany();
        List<Employee> companyEmployees = company.getEmployees();

        for (Employee employee : companyEmployees) {
            WebsocketIdentifier websocketIdentifier = USER_SESSION_CACHE.get(employee.getUser().getId());
            try {
                if (websocketIdentifier != null && websocketIdentifier.getSession() != null) {
                    WsRequestBody notification = new WsRequestBody();
                    notification.setContent(notificationContent);
                    notification.setType("Offer");
                    websocketIdentifier.getSession().sendMessage(new TextMessage(objectMapper.writeValueAsString(notification)));
                }
            } catch (Exception e) {
                log.error("Exception while sending notification: {}", ExceptionUtils.getMessage(e));
            }
        }
    }

    public void sendNotificationDemandCreated(Demand demand) {
        String notificationContent = "A new demand has been created in your city. Demand ID : "+ demand.getId();

        List<Company> companiesInSameCity = companyService.findAllByCity(demand.getAddress().getCity());


        for (Company company : companiesInSameCity) {
            List<Employee> companyEmployees = company.getEmployees();

            for (Employee employee : companyEmployees) {
                WebsocketIdentifier websocketIdentifier = USER_SESSION_CACHE.get(employee.getUser().getId());

                try {
                    if (websocketIdentifier != null && websocketIdentifier.getSession() != null) {
                        WsRequestBody notification = new WsRequestBody();
                        notification.setContent(notificationContent);
                        notification.setType("Demand");
                        websocketIdentifier.getSession().sendMessage(new TextMessage(objectMapper.writeValueAsString(notification)));
                    }
                } catch (Exception e) {
                    log.error("Exception while sending notification: {}", ExceptionUtils.getMessage(e));
                }
            }
        }
    }

    /**
     * Broadcast message to all websocket session cache.
     * @param user user to broadcast.
     */
    private void broadCastAllUserList(final String user) {
        sendMessage("server", user, "online", StringUtils.join(USER_SESSION_CACHE.keySet(), ','));
    }
}