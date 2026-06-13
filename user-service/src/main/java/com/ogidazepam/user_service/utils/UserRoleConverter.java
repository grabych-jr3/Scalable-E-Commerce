package com.ogidazepam.user_service.utils;

import com.ogidazepam.user_service.models.enums.UserRole;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserRoleConverter implements AttributeConverter<UserRole, String> {
    @Override
    public String convertToDatabaseColumn(UserRole userRole) {
        return userRole != null ? userRole.getCode() : null;
    }

    @Override
    public UserRole convertToEntityAttribute(String s) {
        return s != null ? UserRole.formCode(s) : null;
    }
}

