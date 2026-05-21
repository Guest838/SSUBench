package Main.SSUBench.filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class HttpLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(HttpLoggingFilter.class);
    private static final int MAX_PAYLOAD_LOG = 4096;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/actuator");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        int cacheLimit = Integer.MAX_VALUE;
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, cacheLimit);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long duration = System.currentTimeMillis() - start;
            logHttpRequest(wrappedRequest, wrappedResponse, duration);
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void logHttpRequest(ContentCachingRequestWrapper req,
                                ContentCachingResponseWrapper res,
                                long durationMs) {
        String method = req.getMethod();
        String uri = req.getRequestURI();
        int status = res.getStatus();
        String requestId = MDC.get(RequestIdFilter.MDC_KEY);

        String reqBody = shouldLogBody(req.getContentType()) ? readBody(req.getContentAsByteArray()) : "[skipped]";
        String resBody = shouldLogBody(res.getContentType()) ? readBody(res.getContentAsByteArray()) : "[skipped]";

        log.info("HTTP {} {} | Status: {} | Time: {}ms | ID: {} | Req: {} | Res: {}",
                method, uri, status, durationMs, requestId, maskSensitive(reqBody), maskSensitive(resBody));
    }

    private boolean shouldLogBody(String contentType) {
        return contentType != null &&
                (contentType.contains("application/json") || contentType.contains("application/xml"));
    }

    private String readBody(byte[] content) {
        if (content == null || content.length == 0) return "[]";
        String body = new String(content, StandardCharsets.UTF_8);
        return body.length() > MAX_PAYLOAD_LOG ? body.substring(0, MAX_PAYLOAD_LOG) + "..." : body;
    }

    private String maskSensitive(String json) {
        return json.replaceAll("\"(password|token|secret|authorization)\"\\s*:\\s*\"[^\"]*\"", "$1\":\"***\"");
    }
}