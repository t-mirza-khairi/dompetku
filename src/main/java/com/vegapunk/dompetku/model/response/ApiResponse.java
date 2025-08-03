package com.vegapunk.dompetku.model.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiResponse<T> implements Response {
    private String message;
    private T data;
    private Object errors;
}