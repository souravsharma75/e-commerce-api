package in.souravcom.service;

import in.souravcom.dto.RegisterRequest;
import in.souravcom.dto.UserResponse;

public interface UserService {
    UserResponse register(RegisterRequest request);
}
