package org.springframework.web.filter;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.http.HttpHeaders;
import org.springframework.util.DigestUtils;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Custom implementation of a shallow ETag filter that uses SHA-512 for ETag generation.
 * This class is designed to work with Spring Framework 6.x (Spring Boot 3.4.5).
 */
public class Sha512ShallowEtagHeaderFilter extends OncePerRequestFilter {

    private static final String HEADER_ETAG = "ETag";
    private static final String HEADER_IF_NONE_MATCH = "If-None-Match";
    private static final String HEADER_CACHE_CONTROL = "Cache-Control";

    /**
     * The default filter execution method.
     */
	@Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        HttpServletResponse responseToUse = response;
        
        if (!isAsyncDispatch(request) && !response.isCommitted()) {
            responseToUse = new ContentCachingResponseWrapper(response);
        }

        String ifNoneMatch = request.getHeader(HEADER_IF_NONE_MATCH);
        filterChain.doFilter(request, responseToUse);

        if (!isAsyncStarted(request) && !response.isCommitted()) {
            updateResponse(request, responseToUse, ifNoneMatch);
        }
        
        if (responseToUse instanceof ContentCachingResponseWrapper) {
            ((ContentCachingResponseWrapper) responseToUse).copyBodyToResponse();
        }
    }

    /**
     * Update the response based on the ETag value.
     */
    private void updateResponse(HttpServletRequest request, HttpServletResponse response, 
                               String ifNoneMatch) throws IOException {
        if (!(response instanceof ContentCachingResponseWrapper)) {
            return;
        }

        ContentCachingResponseWrapper wrapper = (ContentCachingResponseWrapper) response;
        byte[] body = wrapper.getContentAsByteArray();
        int statusCode = response.getStatus();

        if (statusCode >= 200 && statusCode < 300 && body.length > 0) {
            String eTag = generateETagHeaderValue(body);
            response.setHeader(HEADER_ETAG, eTag);

            if (eTag.equals(ifNoneMatch)) {
                response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
                response.setHeader(HEADER_CACHE_CONTROL, "no-transform");
                response.resetBuffer();
            }
        }
    }

    /**
     * Creates a SHA-512 ETag value from the given response body byte array.
     *
     * @param responseBody the response body byte array
     * @return the ETag value
     */
    protected String generateETagHeaderValue(byte[] responseBody) {
        final HashCode hash = Hashing.sha512().hashBytes(responseBody);
		return "\"" + hash + "\"";
	}
}
