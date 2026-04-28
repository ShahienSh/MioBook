package org.example.API;

import java.time.LocalDateTime;

public class ApiResponse<T> {
    private final String success;
    private final String message;
    private final T data;
    private final LocalDateTime timestamp;

    public ApiResponse(String success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getMessage() {
        return message;
    }

    public String getSuccess() {
        return success;
    }
    
    public T getData() {
        return data;
    }
}
