package com.smartcourier.auth.mapper;

import com.smartcourier.auth.dto.UserResponse;
import com.smartcourier.auth.entity.Role;
import com.smartcourier.auth.entity.User;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-30T15:28:10+0530",
    comments = "version: 1.6.2, compiler: Eclipse JDT (IDE) 3.46.0.v20260407-0427, environment: Java 21.0.10 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        String id = null;
        String fullName = null;
        String email = null;
        Role role = null;
        boolean active = false;
        LocalDateTime createdAt = null;

        id = user.getId();
        fullName = user.getFullName();
        email = user.getEmail();
        role = user.getRole();
        active = user.isActive();
        createdAt = user.getCreatedAt();

        UserResponse userResponse = new UserResponse( id, fullName, email, role, active, createdAt );

        return userResponse;
    }
}
