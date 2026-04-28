package org.example;

import java.time.LocalDateTime;

public class ApiResponse<T> {
    private final String status;
    private final LocalDateTime timestamp;
    private final String message;
    private final Object data;

    public ApiResponse(String status, String message, Object data) {
        this.status = status;
        this.timestamp = LocalDateTime.now();
        this.message = message;
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    public String getMessage() {
        return message;
    }
    public String getStatus() {
        return status;
    }
    public Object getData() {
        return data;
    }
}
