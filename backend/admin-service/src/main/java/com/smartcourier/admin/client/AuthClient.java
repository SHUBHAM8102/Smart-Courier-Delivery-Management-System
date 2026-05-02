package com.smartcourier.admin.client;

import com.smartcourier.admin.dto.UserResponse;
import java.util.List;

public interface AuthClient {

    List<UserResponse> getUsers();
}
