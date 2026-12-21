package in.souravcom.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 255) String fullName,
        @NotBlank @Size(max = 255) @Email String email,
        @NotBlank @Size(min = 6, max = 72) String password
) {
}
