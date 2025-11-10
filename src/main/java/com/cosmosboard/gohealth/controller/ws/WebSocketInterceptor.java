package com.cosmosboard.gohealth.controller.ws;

import com.cosmosboard.gohealth.security.JwtTokenProvider;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketInterceptor extends HttpSessionHandshakeInterceptor {

    private final JwtTokenProvider jwtTokenProvider;

    public boolean beforeHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                                   @NonNull WebSocketHandler wsHandler, @NonNull Map<String, Object> attributes) {
        log.debug("Received an incoming websocket channel request");

        String token = getTokenFromPath(request.getURI().getPath());

        if (token == null || !jwtTokenProvider.validateToken(token)) {
            log.error("Invalid token or token not present in WebSocket request");
            return false;
        }

        return true;
    }

    public void afterHandshake(@NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response,
                               @NonNull WebSocketHandler wsHandler, Exception exception) {
        System.out.println("afterHandshake");
    }

    private String getTokenFromPath(String path) {
        if (path == null || path.isEmpty())
            return null;

        String[] fields = path.split("/");

        if (fields.length == 0)
            return null;

        try {
            return fields[2];
        } catch (IndexOutOfBoundsException e) {
            log.error("Cannot find user or channel id from the path!. Ex: {}", e.getMessage());
        }
        return null;
    }
}