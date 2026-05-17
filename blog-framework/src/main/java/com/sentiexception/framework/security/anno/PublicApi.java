package com.sentiexception.framework.security.anno;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PublicApi {
    boolean operationalAuth() default false;
}
