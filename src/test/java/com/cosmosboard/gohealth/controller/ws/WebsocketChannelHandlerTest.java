package com.cosmosboard.gohealth.controller.ws;

import com.cosmosboard.gohealth.dto.websocket.WebsocketIdentifier;
import com.cosmosboard.gohealth.factory.Factory;
import com.cosmosboard.gohealth.security.JwtTokenProvider;
import com.cosmosboard.gohealth.service.WebSocketCacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Slf4j
@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Tests for WebsocketChannelHandler")
public class WebsocketChannelHandlerTest {
    @InjectMocks private WebsocketChannelHandler websocketChannelHandler;

    @Mock private WebSocketCacheService webSocketCacheService;

    @Mock private ObjectMapper objectMapper;

    @Mock private JwtTokenProvider jwtTokenProvider;

    @Mock private WebSocketSession webSocketSession;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Nested
    @DisplayName("Test class for WebSocketChannelHandler afterConnectionEstablished scenarios")
    class AfterConnectionEstablishedTest {
        @Test
        void givenWebSocketSession_whenAfterConnectionEstablishedWithNullUri_thenReturn() throws IOException {
            // Given
            when(webSocketSession.getUri()).thenReturn(null);

            // When
            websocketChannelHandler.afterConnectionEstablished(webSocketSession);

            // Then
            verify(webSocketSession).close(CloseStatus.BAD_DATA);
        }

        @Test
        void givenWebSocketSession_whenAfterConnectionEstablishedWithUnacceptableUri_thenReturn() throws Exception {
            // Given
            String uri = "/unacceptable-uri";
            when(webSocketSession.getUri()).thenReturn(new URI(uri));

            // When
            websocketChannelHandler.afterConnectionEstablished(webSocketSession);

            // Then
            verify(webSocketSession).close(CloseStatus.NOT_ACCEPTABLE);
        }

    }
}
