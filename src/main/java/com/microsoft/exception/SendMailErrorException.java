package com.microsoft.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SendMailErrorException extends RuntimeException {
    private String description;
    public SendMailErrorException(String description) {
        this.description = description;
    }
}
