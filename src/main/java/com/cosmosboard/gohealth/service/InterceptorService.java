package com.cosmosboard.gohealth.service;

import com.cosmosboard.gohealth.entity.Employee;
import com.cosmosboard.gohealth.entity.User;
import com.cosmosboard.gohealth.security.AuthenticationService;
import com.cosmosboard.gohealth.security.Authorize;
import com.cosmosboard.gohealth.util.AppConstants;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.MethodParameter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@Transactional
@RequiredArgsConstructor
public class InterceptorService implements HandlerInterceptor {
    private final AuthenticationService authenticationService;

    private final UserService userService;

    private final EmployeeService employeeService;

    /**
     * Interception point before the execution of a handler.
     *
     * @param request -- Request information for HTTP servlets.
     * @param response -- It is where the servlet can write information about the data it will send back.
     * @param handler -- Class Object is the root of the class hierarchy.
     * @return -- true or false or AccessDeniedException
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        HandlerMethod handlerMethod;
        try {
            handlerMethod = (HandlerMethod) handler;
        } catch (ClassCastException e) {
            return true;
        }
        validateQueryParams(request, handlerMethod);
        Authorize authorizeAnnotation = getAuthorizeAnnotation(handlerMethod);
        if (authorizeAnnotation != null && !hasAnnotationRole(authorizeAnnotation)) {
            log.error("Throwing AccessDeniedException because role is not valid for api");
            throw new AccessDeniedException("You are not allowed to perform this operation");
        }
        return true;
    }

    /**
     * Validation of the request params to check unhandled ones
     *
     * @param request -- Request information for HTTP servlets.
     * @param handler -- Encapsulates information about a handler method consisting of a method
     */
    private void validateQueryParams(HttpServletRequest request, HandlerMethod handler) {
        List<String> queryParams = Collections.list(request.getParameterNames());
        MethodParameter[] methodParameters = handler.getMethodParameters();
        List<String> expectedParams = new ArrayList<>(methodParameters.length);

        for (MethodParameter methodParameter : methodParameters) {
            RequestParam requestParam = methodParameter.getParameterAnnotation(RequestParam.class);
            if (requestParam != null){
                if (StringUtils.hasText(requestParam.name()))
                    expectedParams.add(requestParam.name());
                else {
                    methodParameter.initParameterNameDiscovery(new DefaultParameterNameDiscoverer());
                    expectedParams.add(methodParameter.getParameterName());
                }
            }
        }
        queryParams.removeAll(expectedParams);
        if (!queryParams.isEmpty()){
            log.error("Unexpected parameters: {}", queryParams);
            throw new InvalidParameterException("unexpected parameter: " + queryParams);
        }
    }

    /**
     * Get infos for Authorize annotation that defined for class or method
     *
     * @param handlerMethod -- RequestMapping method that reached to server
     * @return -- Authorize annotation or null
     */
    private Authorize getAuthorizeAnnotation(HandlerMethod handlerMethod) {
        Method method = handlerMethod.getMethod();
        if (method.isAnnotationPresent(Authorize.class))
            return method.getAnnotation(Authorize.class);
        if (method.getDeclaringClass().isAnnotationPresent(Authorize.class))
            return method.getDeclaringClass().getAnnotation(Authorize.class);
        if (method.getClass().isAnnotationPresent(Authorize.class))
            return method.getClass().getAnnotation(Authorize.class);
        return null;
    }

    /**
     * Checks the roles of user for defined Authorize annotation
     * @param authorize - parameter that has roles
     * @return -- false if not authorized
     * @throws BadCredentialsException -- throws BadCredentialsException
     * @throws AccessDeniedException -- throws AccessDeniedException
     */
    private boolean hasAnnotationRole(Authorize authorize) throws BadCredentialsException, AccessDeniedException {
        if (authenticationService.getPrinciple() == null) {
            log.error("You have to be authenticated to perform this operation");
            throw new BadCredentialsException("You have to be authenticated to perform this operation");
        }
        try {
            if (!authenticationService.isAuthorized(authorize.roles())){
                log.error("Authorization is failed.");
                return false;
            }
            boolean hasConsultantRole = Arrays.stream(authorize.roles()).anyMatch("consultant"::equalsIgnoreCase);
            if (authorize.isOwer() && hasConsultantRole) {
                User user = userService.getUser();
                Optional<Employee> employeeOptional = employeeService.existByUserAndIsOwner(user, true);
                if (employeeOptional.isPresent()) {
                    Employee employee = employeeOptional.get();
                    if (AppConstants.CompanyStatusEnum.APPROVED != employee.getCompany().getStatus()) {
                        log.error("Company is not approved yet...");
                        return false;
                    }
                    return employee.isOwner() == authorize.isOwer() ||
                            user.getRoles().stream().anyMatch(r -> r.getName().equals(AppConstants.RoleEnum.ADMIN));
                }
                log.trace("Consultant is not authorized to perform this operation");
                return false;
            }
        } catch (Exception ex) {
            log.trace("Exception occurred while authorizing. Ex: {}", ExceptionUtils.getStackTrace(ex));
            return false;
        }
        return true;
    }
}