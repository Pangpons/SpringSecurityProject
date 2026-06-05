package com.pangpons.springsecurityproject.dto.responses;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse<T> {
    private int status;
    private String error;
    private Object message;
    private T data;
}
