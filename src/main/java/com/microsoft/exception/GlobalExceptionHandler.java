package com.microsoft.exception;

import com.microsoft.frankapisdk.commen.BaseApiResponse;
import com.microsoft.frankapisdk.commen.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public BaseApiResponse exceptionHandler(Exception e, HttpServletRequest request) {
        String requestId = request.getHeader("RequestId");
        log.error("云API服务器出错", e);
        return BaseApiResponse.error(ErrorCode.InternalError, "服务器内部出现错误，请稍后重试或者联系客服人员帮忙解决。", requestId);
    }

}
