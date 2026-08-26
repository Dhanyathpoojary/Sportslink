package com.sportlink.dto;

import com.sportlink.model.PlayerLevel;
import com.sportlink.model.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RegisterRequest {
    @Email @NotBlank
    private String email;

    @NotBlank @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank
    private String fullName;

    @NotEmpty
    private List<Role> roles = new ArrayList<>();

    private PlayerLevel level;

    @NotEmpty
    private List<String> sports = new ArrayList<>();

    private String location;

    private String bio;
}
