package in.souravcom.dto;

import in.souravcom.entity.User;
import in.souravcom.enums.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {
    public static  UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
