package com.microsoft.model.response;

import com.microsoft.frankapisdk.commen.ApiResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class GetMyNameResponse extends ApiResponse {
    private String myName;
    public GetMyNameResponse(String myName, String requestId) {
        this.myName = myName;
        this.setRequestId(requestId);
    }
}
