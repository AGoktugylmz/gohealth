package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.dto.websocket.WebsocketIdentifier;
import com.cosmosboard.gohealth.dto.websocket.WsRequestBody;
import com.cosmosboard.gohealth.exception.NotFoundException;
import com.cosmosboard.gohealth.factory.Factory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for WebSocketCacheService")
public class WebSocketCacheServiceTest {
    @InjectMocks WebSocketCacheService webSocketCacheService;

    @Mock private ObjectMapper objectMapper;

    @Mock private MessageService messageService;

    @Mock private SimpMessageSendingOperations simpMessageSendingOperations;

    @Mock  private MessageSourceService messageSourceService;

    @Mock private UserService userService;

    @Mock private CompanyService companyService;

    private final WebsocketIdentifier websocketIdentifier = Factory.createWebsocketIdentifier();

    private static final String USER_NOT_FOUND_MESSAGE = "User not found in db for user : {}, returning... ";

    private static final Map<String, WebsocketIdentifier> USER_SESSION_CACHE = new ConcurrentHashMap<>();

    @Nested
    @DisplayName("Test class for WebSocketCacheService getAllWebSocketSession scenarios")
    class GetAllWebSocketSessionTest {
        @Test
        void given_whenGetAllWebSocketSession_thenAssertBody() {

        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService put scenarios")
    class PutTest {
        @Test
        void givenWebsocketIdentifier_whenPut_thenAssertBody() {

        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService getOrDefault scenarios")
    class GetOrDefaultTest {
        @Test
        void givenKey_whenGetOrDefault_thenAssertBody() {
            // Given
            String key = "user1";
            Map<String, WebsocketIdentifier> userSessionCache = webSocketCacheService.getAllWebSocketSession();
            userSessionCache.put(key, websocketIdentifier);

            // When
            WebsocketIdentifier result = webSocketCacheService.getOrDefault(key);

            // Then
            assertNotNull(result);
            assertEquals(WebsocketIdentifier.class, result.getClass());
        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService deleteSession scenarios")
    class DeleteSessionTest {
        @Test
        void givenKey_whenDeleteSession_thenAssertBody() {
        }

        @Test
        void givenKey_whenDeleteSession_thenError() {
            // Given
            String key = "user1";
            Map<String, WebsocketIdentifier> userSessionCache = webSocketCacheService.getAllWebSocketSession();
            userSessionCache.put(key, websocketIdentifier);

            // When
            webSocketCacheService.deleteSession(key);

            // Then
        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService sendPrivateMessage scenarios")
    class SendPrivateMessageTest {
        @Test
        void givenWsRequestBody_whenSendPrivateMessage_thenAssertBody() {
        }

        @Test
        void givenWsRequestBody_whenSendPrivateMessageWithUserFromNotFoundInDB_thenNotFoundException() {
        }

        @Test
        void givenWsRequestBody_whenSendPrivateMessageWithUserNotFoundInCache_thenError() {
        }

        @Test
        void givenWsRequestBody_whenSendPrivateMessageWithUserToNotFoundInDB_thenNotFoundException() {
        }

        @Test
        void givenWsRequestBody_whenSendPrivateMessageWithUserToNotInCompany_thenError() {
        }

        @Test
        void givenWsRequestBody_whenSendPrivateMessageWithExceptionWhileSendingMessage_thenException() {
        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService retrieveMessages scenarios")
    class RetrieveMessagesTest {
        @Test
        void givenWsRequestBody_whenRetrieveMessages_thenAssertBody() {
        }

        @Test
        void givenWsRequestBody_whenRetrieveMessagesWithUserFromNotFoundInDB_thenNotFoundException() {
        }

        @Test
        void givenWsRequestBody_whenRetrieveMessagesWithUserToNotFoundInDB_thenNotFoundException() {
        }

        @Test
        void givenWsRequestBody_whenRetrieveMessagesWithExceptionWhileSendingMessage_thenException() {
        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService sendMessage scenarios")
    class SendMessageTest {
        @Test
        void givenFromAndToAndTypeAndPayload_whenSendMessage_thenAssertBody() {
        }

        @Test
        void givenFromAndToAndTypeAndPayload_whenSendMessageWithUserFromNotFoundInCache_thenError() {
        }

        @Test
        void givenFromAndToAndTypeAndPayload_whenSendMessageWithExceptionWhileSendingMessage_thenException() {
        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService sendNotificationToEmployees scenarios")
    class SendNotificationToEmployeesTest {
        @Test
        void givenOffer_whenSendNotificationToEmployees_thenAssertBody() {
        }

        @Test
        void givenOffer_whenSendNotificationToEmployeesWithExceptionWhileSendingMessage_thenException() {
        }
    }

    @Nested
    @DisplayName("Test class for WebSocketCacheService sendNotificationDemandCreated scenarios")
    class SendNotificationDemandCreatedTest {
        @Test
        void givenDemand_whenSendNotificationDemandCreated_thenAssertBody() {
        }

        @Test
        void givenDemand_whenSendNotificationDemandCreatedWithExceptionWhileSendingMessage_thenException() {
        }
    }
}
