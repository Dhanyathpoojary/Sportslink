package com.sportlink.dto;

import com.sportlink.model.PlayerLevel;
import com.sportlink.model.Role;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProfileUpdateRequest {
    private String fullName;
    private String bio;
    private String location;
    private PlayerLevel level;

    @NotEmpty
    private List<Role> roles = new ArrayList<>();

    @NotEmpty
    private List<String> sports = new ArrayList<>();
}
