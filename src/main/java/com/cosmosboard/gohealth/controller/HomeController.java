package com.cosmosboard.gohealth.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.cosmosboard.gohealth.security.Authorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/v1")
@SecurityRequirement(name = "bearerAuth")
public class HomeController extends BaseController {
    @GetMapping("/onlyUser")
    @Authorize(roles = {"USER"})
    public String onlyUser() {
        return "USER";
    }

    @GetMapping("/onlyAdmin")
    @Authorize(roles = {"ADMIN"})
    public String onlyAdmin() {
        return "ADMIN";
    }

    @GetMapping("/onlyConsultant")
    @Authorize(roles = {"CONSULTANT", "ADMIN"}, isOwer = true)
    public String onlyConsultant() {
        return "CONSULTANT with owner";
    }
}
