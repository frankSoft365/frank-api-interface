package com.microsoft.model.response;

import com.microsoft.frankapisdk.commen.ApiResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendMailResponse extends ApiResponse {
    private String verifyCode;
    public SendMailResponse(String verifyCode, String requestId) {
        this.verifyCode = verifyCode;
        this.setRequestId(requestId);
    }

    @Override
    public void setRequestId(String requestId) {
        super.setRequestId(requestId);
    }

    @Override
    public String getRequestId() {
        return super.getRequestId();
    }
}
