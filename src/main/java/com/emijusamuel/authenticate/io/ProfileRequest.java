package com.emijusamuel.authenticate.io;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ProfileRequest {
    @NotBlank(message = "Name field should not be empty")
    private String name;
    @Email(message = "Enter a valid email address")
    @NotNull(message = "Email field cannot be empty")
    private String email;
    @Size(min = 6, message = "password must contain at least 6 characters")
    private String password;

}
