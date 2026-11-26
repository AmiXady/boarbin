package kz.amixady.boarbin.auth.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import kz.amixady.boarbin.user.domain.EmailAddress;

public record LoginRequest(
        @NotBlank(message = "Email must not be blank")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password must not be blank")
        String password
) {
}


