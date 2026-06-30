package com.microsoft.controller;

import com.microsoft.exception.SendMailErrorException;
import com.microsoft.frankapisdk.commen.BaseApiResponse;
import com.microsoft.frankapisdk.commen.ErrorCode;
import com.microsoft.frankapisdk.model.SendMailRequest;
import com.microsoft.frankapisdk.model.User;
import com.microsoft.model.response.GetMyNameResponse;
import com.microsoft.model.response.SendMailResponse;
import com.microsoft.model.response.SimpleHelloResponse;
import com.microsoft.utils.DnsMxUtil;
import com.microsoft.utils.EmailUtil;
import com.microsoft.utils.EmailValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.*;

@Slf4j
@Tag(name = "frank-api-interface-所有接口组")
@RestController
@RequestMapping("/api")
public class ApiController {

    /**
     * 邮箱服务队列
     */
    private final BlockingQueue<MailTask> mailTasksQueue = new ArrayBlockingQueue<>(1000);
    /**
     * 消费者线程池
     */
    private final ExecutorService mailWorker = Executors.newSingleThreadExecutor();

    /**
     * 消费者
     */
    @PostConstruct
    public void startMailWorker() {
        mailWorker.execute(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    MailTask mailTask = mailTasksQueue.take();
                    doSendMail(mailTask);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    @Resource
    private EmailUtil emailUtil;

    public static final String REQUEST_ID = "RequestId";

    @Operation(summary = "GET-获取HelloWorld字符串")
    @GetMapping("/simpleHello")
    public BaseApiResponse helloWorld(HttpServletRequest request) {
        String requestId = request.getHeader(REQUEST_ID);
        return BaseApiResponse.success(new SimpleHelloResponse("Hello World!", requestId));
    }

    @Operation(summary = "POST-提供姓名获取包含姓名的字符串")
    @PostMapping("/getMyName")
    public BaseApiResponse getMyName(@RequestBody User user, HttpServletRequest request) {
        String requestId = request.getHeader(REQUEST_ID);
        if (user == null) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "请求参数非法", requestId);
        }
        String name = user.getName();
        if (name == null) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "请求参数非法", requestId);
        }
        return BaseApiResponse.success(new GetMyNameResponse("My name is " + name, requestId));
    }

    @Operation(summary = "POST-向目标邮箱地址发送验证码")
    @PostMapping("/sendMail")
    public BaseApiResponse sendMail(@RequestBody SendMailRequest sendMailRequest, HttpServletRequest request) {
        String requestId = request.getHeader(REQUEST_ID);
        if (sendMailRequest == null) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "请求参数为空", requestId);
        }
        String toEmail = sendMailRequest.getToEmail();
        String subject = sendMailRequest.getSubject();
        String businessName = sendMailRequest.getBusinessName();
        if (StringUtils.isAnyBlank(toEmail, subject, businessName)) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "服务参数缺失", requestId);
        }
        boolean validateParam = EmailUtil.validateParam(toEmail, subject, businessName);
        if (!validateParam) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "服务参数不合法", requestId);
        }
        // 1. 截取域名
        String domain = DnsMxUtil.getEmailDomain(toEmail);
        // 2. 校验TLD，拦截明显笔误
        if (!EmailValidator.isTldValid(domain)) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "邮箱域名无效", requestId);
        }
        // 3. 带缓存校验MX
        if (!DnsMxUtil.hasMxRecord(domain)) {
            return BaseApiResponse.error(ErrorCode.InvalidParameter, "邮箱域名无效", requestId);
        }
        String code = EmailUtil.getCode();
        String content = "验证码 : " + code;
        MailTask mailTask = new MailTask(businessName, toEmail, subject, content, requestId);
        boolean offer = mailTasksQueue.offer(mailTask);
        if (!offer) {
            return BaseApiResponse.error(ErrorCode.InternalError, "邮件发送服务：服务繁忙，发送失败，请稍后重试", requestId);
        }
        return BaseApiResponse.success(new SendMailResponse(code, requestId));
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    static class MailTask {
        private String businessName;
        private String toEmail;
        private String subject;
        private String content;
        private String requestId;
    }

    private void doSendMail(MailTask mailTask) {
        try {
            emailUtil.sendText(mailTask.getBusinessName(), mailTask.getToEmail(), mailTask.getSubject(), mailTask.getContent());
        } catch (SendMailErrorException e) {
            log.error("ErrorCode.InternalError : {}, {}, {}", "邮件发送服务：邮件发送失败！", mailTask.getRequestId(), e.getDescription());
        }
    }
}

