package com.sentiexception.infrastructure.sms.api;

public interface SmsVerificationService {

    /**
     * 给用户发送验证码
     * @param scene 业务类型对象，用于指定需要验证码的业务
     * @param phone 用户手机号
     */
    void sendSmsCode(SmsScene scene, String phone);

    /**
     * 校验用户输入的验证码是否正确，并在验证成功后发放手机号验证令牌
     * @param scene 业务类型对象，用于指定需要验证码的业务
     * @param phone 用户手机号
     * @param code 用户输入的验证码
     * @return 手机号验证令牌
     */
    String checkSmsCode(SmsScene scene, String phone, String code);

    /**
     * 校验手机号验证令牌
     * @param scene 业务类型对象，用于指定需要验证码的业务
     * @param token 手机号验证令牌
     * @return 该验证令牌对应的手机号
     */
    String consumeToken(SmsScene scene, String token);
}
