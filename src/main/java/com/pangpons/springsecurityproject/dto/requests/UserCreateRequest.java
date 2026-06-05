package com.pangpons.springsecurityproject.dto.requests;

import com.pangpons.springsecurityproject.annotations.UniqueOnCreated;
import com.pangpons.springsecurityproject.entities.UserEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UserCreateRequest {
    @NotBlank
    @Size(min = 3, max = 30)
    @UniqueOnCreated(entity = UserEntity.class, column = "username")
    private String username;

    @NotBlank
    @Size(min = 8, max = 10)
    private String password;
}
