package com.sentiexception.infrastructure.code.email;

import com.sentiexception.infrastructure.email.model.HtmlEmailMessage;


/**
 * 用函数式接口实现策略模式，延迟构造 HtmlEmailMessage
 * 组件内部调用函数式接口，掌握code、expireMinutes；外部业务掌握具体邮件内容生成规则。
 */
@FunctionalInterface
public interface EmailCodeMessageFactory {
    HtmlEmailMessage create(String code, Integer expireMinutes);
}
