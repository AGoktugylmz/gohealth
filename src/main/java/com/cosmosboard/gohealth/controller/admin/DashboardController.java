package com.cosmosboard.gohealth.controller.admin;

import com.cosmosboard.gohealth.controller.BaseController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("AdminHomeController")
@RequestMapping("/v1/admin/dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController extends BaseController {
    @GetMapping
    public ResponseEntity<String> index() {
        return ResponseEntity.ok("Admin dashboard");
    }
}
