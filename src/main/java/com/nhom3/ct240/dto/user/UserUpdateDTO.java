package com.nhom3.ct240.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nhom3.ct240.entity.enums.Role;
import lombok.Data;

@Data
public class UserUpdateDTO {
    private String fullName;
    private String avatarUrl;
    private String password;
    private Role role;

    @JsonProperty("active")
    private Boolean active;
}