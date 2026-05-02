package com.smartcourier.auth.mapper;

import com.smartcourier.auth.dto.UserResponse;
import com.smartcourier.auth.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
