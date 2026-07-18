package com.ogidazepam.user_service.controllers;

import com.ogidazepam.user_service.models.dtos.CustomerLogin;
import com.ogidazepam.user_service.models.dtos.CustomerRegister;
import com.ogidazepam.user_service.security.CustomUserDetails;
import com.ogidazepam.user_service.security.JwtService;
import com.ogidazepam.user_service.services.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<Void> registerCustomer(@RequestBody @Valid CustomerRegister dto){
        customerService.register(dto);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<String> authCustomer(@RequestBody @Valid CustomerLogin dto){
        String jwt = customerService.login(dto);
        return new ResponseEntity<>(jwt, HttpStatus.OK);
    }
}
