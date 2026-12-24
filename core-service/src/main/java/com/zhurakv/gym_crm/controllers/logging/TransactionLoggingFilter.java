package com.zhurakv.gym_crm.controllers.logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

@Component
public class TransactionLoggingFilter implements Filter {

    public static final String TRANSACTION_HEADER = "X-Transaction-Id";
    public static final String TRANSACTION_MDC_KEY = "transactionId";

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionLoggingFilter.class);
    private static final Pattern SECRET_FIELD =
            Pattern.compile("(\"(?:password|oldPassword|newPassword)\"\\s*:\\s*\")[^\"]*(\")");
    private static final int MAX_BODY_LENGTH = 2000;

    @Override
    public void doFilter(
            final ServletRequest servletRequest,
            final ServletResponse servletResponse,
            final FilterChain chain
    ) throws IOException, ServletException {
        final HttpServletRequest request = new ContentCachingRequestWrapper((HttpServletRequest) servletRequest, 10_000);
        final HttpServletResponse response = new ContentCachingResponseWrapper((HttpServletResponse) servletResponse);

        final String incoming = request.getHeader(TRANSACTION_HEADER);
        final String transactionId = incoming == null || incoming.isBlank()
                ? UUID.randomUUID().toString()
                : incoming;

        MDC.put(TRANSACTION_MDC_KEY, transactionId);
        response.setHeader(TRANSACTION_HEADER, transactionId);
        try {
            chain.doFilter(request, response);
        } finally {
            log((ContentCachingRequestWrapper) request, (ContentCachingResponseWrapper) response);
            ((ContentCachingResponseWrapper) response).copyBodyToResponse();
            MDC.remove(TRANSACTION_MDC_KEY);
        }
    }

    private static void log(final ContentCachingRequestWrapper request, final ContentCachingResponseWrapper response) {
        final String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
        LOGGER.info(
                "REST call {} {}{} request={} -> status={} response={}",
                request.getMethod(),
                request.getRequestURI(),
                query,
                mask(request.getContentAsByteArray()),
                response.getStatus(),
                mask(response.getContentAsByteArray())
        );
    }

    static String mask(final byte[] body) {
        if (body.length == 0) {
            return "-";
        }
        String text = SECRET_FIELD.matcher(new String(body, StandardCharsets.UTF_8)).replaceAll("$1***$2");
        if (text.length() > MAX_BODY_LENGTH) {
            text = text.substring(0, MAX_BODY_LENGTH) + "...";
        }
        return text;
    }

}
