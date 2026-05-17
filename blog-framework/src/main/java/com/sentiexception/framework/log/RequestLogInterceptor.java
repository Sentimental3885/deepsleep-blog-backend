package com.sentiexception.framework.log;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

@Slf4j
@Component
public class RequestLogInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER_ATTR = "currentUserId";
    private static final String PUBLIC_REQUEST_USER_ID = "N/A";

    private static final String TRACE_ID_MDC_KEY = "traceId";
    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    private static final String CLIENT_IP_HEADER = "X-Real-IP";

    private static String generateRandomTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static final String REQUEST_START_TIME_ATTR = "requestStartTime";

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {

        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (traceId == null || traceId.isBlank()) {
            traceId = generateRandomTraceId();
        }

        MDC.put(TRACE_ID_MDC_KEY, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);

        request.setAttribute(REQUEST_START_TIME_ATTR, System.currentTimeMillis());


        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            @Nullable Exception ex
    ) {

        try {

            Object userIdAttr = request.getAttribute(CURRENT_USER_ATTR);
            String userId = userIdAttr == null
                    ? PUBLIC_REQUEST_USER_ID
                    : userIdAttr.toString();

            String clientIp = request.getHeader(CLIENT_IP_HEADER);

            Long startTime = (Long) request.getAttribute(REQUEST_START_TIME_ATTR);
            long costMs = startTime == null ? -1 : System.currentTimeMillis() - startTime;

            log.info("处理请求 | 请求接口：{} {} | httpStatus={} clientIp={} userId={} costMs={} ex={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    clientIp,
                    userId,
                    costMs,
                    ex == null ? null : ex.getClass().getSimpleName()
            );

        } finally {
            MDC.remove(TRACE_ID_MDC_KEY);
        }

    }
}
