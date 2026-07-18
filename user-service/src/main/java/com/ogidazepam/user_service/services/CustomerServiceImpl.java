package com.ogidazepam.user_service.services;

import com.ogidazepam.user_service.exceptions.EmailAlreadyExistsException;
import com.ogidazepam.user_service.feign.CartServiceClient;
import com.ogidazepam.user_service.models.dtos.CustomerLogin;
import com.ogidazepam.user_service.models.dtos.CustomerRegister;
import com.ogidazepam.user_service.models.entities.Customer;
import com.ogidazepam.user_service.models.enums.UserRole;
import com.ogidazepam.user_service.repository.CustomerRepository;
import com.ogidazepam.user_service.security.CustomUserDetails;
import com.ogidazepam.user_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService{

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final CartServiceClient cartServiceClient;
    private final CustomerRepository customerRepository;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public void register(CustomerRegister dto) {
        if(customerRepository.existsByEmail(dto.getEmail())){
            log.warn("Registration failed: email {} already exists", dto.getEmail());
            throw new EmailAlreadyExistsException("Email already exists");
        }

        Customer customer = toEntity(dto);

        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        customer.setRole(UserRole.USER);

        customerRepository.save(customer);
        cartServiceClient.createCart(customer.getEmail());
        log.info("User {} registered successfully", dto.getEmail());
    }

    @Override
    public String login(CustomerLogin dto){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.getEmail(),
                        dto.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        log.info("User {} signed in successfully", dto.getEmail());
        return jwtService.generateToken(userDetails);
    }

    private Customer toEntity(CustomerRegister dto){
        Customer customer = new Customer();

        customer.setEmail(dto.getEmail());
        customer.setPassword(dto.getPassword());
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());

        return customer;
    }
}
