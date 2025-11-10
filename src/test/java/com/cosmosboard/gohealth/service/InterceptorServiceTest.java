package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.security.AuthenticationService;
import com.cosmosboard.gohealth.security.Authorize;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.method.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Test for InterceptorService")
public class InterceptorServiceTest {
    @InjectMocks private InterceptorService interceptorService;

    @Mock private UserService userService;
    @Mock private EmployeeService employeeService;
    @Mock private AuthenticationService authenticationService;

    @Nested
    @DisplayName("Test class for InterceptorService preHandle scenarios")
    class PreHandleTest {
        @Test
        void givenHttpServletRequestAndHttpServletResponseAndObject_whenPreHandle_thenAssertBody() {

        }
    }
}
