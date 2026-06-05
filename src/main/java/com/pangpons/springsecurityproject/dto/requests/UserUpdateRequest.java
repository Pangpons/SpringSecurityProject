package com.pangpons.springsecurityproject.dto.requests;

import com.pangpons.springsecurityproject.annotations.*;
import com.pangpons.springsecurityproject.entities.UserEntity;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
@UniqueOnUpdated(entity = UserEntity.class, column = "username")
@ChangePassword(entity = UserEntity.class, column = "password")
public class UserUpdateRequest {

    @Size(min = 3, max = 30)
    private String username;

    @Password
    @Size(min = 8, max = 10)
    private String password;

    @NewPassword
    @Size(min = 8, max = 10)
    private String newPassword;

    @Confirm
    @Size(min = 8, max = 10)
    private String newPasswordConfirm;

}
