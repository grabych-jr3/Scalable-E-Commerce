package com.ogidazepam.user_service.services;

import com.ogidazepam.user_service.models.dtos.CustomerLogin;
import com.ogidazepam.user_service.models.dtos.CustomerRegister;

public interface CustomerService {
    void register(CustomerRegister dto);
    String login(CustomerLogin dto);
}
