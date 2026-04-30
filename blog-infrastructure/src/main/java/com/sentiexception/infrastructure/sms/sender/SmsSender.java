package com.sentiexception.infrastructure.sms.sender;

import com.sentiexception.infrastructure.sms.exception.SmsProviderException;

public interface SmsSender {
    /**
     * 向指定手机号发送验证码
     * @param phone 手机号
     * @param smsCode 验证码
     */
    void send(String phone, String smsCode) throws SmsProviderException;
}
