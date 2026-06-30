package com.microsoft.model.response;

import com.microsoft.frankapisdk.commen.ApiResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SimpleHelloResponse extends ApiResponse {
    private String helloMessage;

    public SimpleHelloResponse(String helloMessage, String requestId) {
        this.helloMessage = helloMessage;
        this.setRequestId(requestId);
    }
}
