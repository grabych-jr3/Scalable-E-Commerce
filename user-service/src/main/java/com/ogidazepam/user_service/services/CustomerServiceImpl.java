package com.ogidazepam.user_service.services;

import com.ogidazepam.user_service.exceptions.EmailAlreadyExistsException;
import com.ogidazepam.user_service.feign.CartServiceClient;
import com.ogidazepam.user_service.models.dtos.CustomerRegister;
import com.ogidazepam.user_service.models.entities.Customer;
import com.ogidazepam.user_service.models.enums.UserRole;
import com.ogidazepam.user_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService{

    private final PasswordEncoder passwordEncoder;
    private final CartServiceClient cartServiceClient;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public void register(CustomerRegister dto) {
        if(customerRepository.existsByEmail(dto.getEmail())){
            throw new EmailAlreadyExistsException("Email already exists");
        }

        Customer customer = toEntity(dto);

        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        customer.setRole(UserRole.USER);

        customerRepository.save(customer);
        cartServiceClient.createCart(customer.getEmail());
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
