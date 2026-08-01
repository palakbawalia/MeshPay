
package com.meshPay.controller;

import com.meshPay.dto.LoginRequest;
import com.meshPay.dto.LoginResponse;
import com.meshPay.security.DemoUserStore;
import com.meshPay.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final DemoUserStore demoUserStore;
    private final JwtService jwtService;

    public AuthController(DemoUserStore demoUserStore, JwtService jwtService) {
        this.demoUserStore = demoUserStore;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        if (!demoUserStore.isValid(request.getUsername(), request.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        String token = jwtService.generateToken(request.getUsername());
        return ResponseEntity.ok(new LoginResponse(token));
    }
}