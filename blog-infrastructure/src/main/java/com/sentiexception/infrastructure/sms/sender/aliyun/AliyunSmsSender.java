package com.sentiexception.infrastructure.sms.sender.aliyun;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import com.sentiexception.infrastructure.sms.exception.SmsProviderException;
import com.sentiexception.infrastructure.sms.sender.SmsSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class AliyunSmsSender implements SmsSender {

    private final Client smsClient;
    private final AliyunSmsProperties aliyunSmsProperties;

    private static final String TEMPLATE_PARAM_FORMAT = """
        {
            "code": "%s",
            "min": "5"
        }
    """;

    @Override
    public void send(String phone, String smsCode) {
        SendSmsVerifyCodeRequest sendSmsVerifyCodeRequest = new SendSmsVerifyCodeRequest()
                .setPhoneNumber(phone)
                .setSignName(aliyunSmsProperties.signName())
                .setTemplateCode(aliyunSmsProperties.templateCode())
                .setTemplateParam(String.format(TEMPLATE_PARAM_FORMAT, smsCode));
        RuntimeOptions runtime = new RuntimeOptions();

        try {
            SendSmsVerifyCodeResponse response = smsClient.sendSmsVerifyCodeWithOptions(sendSmsVerifyCodeRequest, runtime);
            if (response == null || response.body == null || !response.body.success) {
                log.error(new com.google.gson.Gson().toJson(response));
                throw new SmsProviderException("阿里云短信验证码发送失败！");
            }
        } catch (TeaException te) {
            log.error("验证码发送失败，错误信息：{}，诊断地址：{}", te.getMessage(), te.getData().get("Recommend"));
            throw new SmsProviderException("阿里云短信验证码发送失败！");
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new SmsProviderException("阿里云短信验证码发送失败！");
        }
    }
}
