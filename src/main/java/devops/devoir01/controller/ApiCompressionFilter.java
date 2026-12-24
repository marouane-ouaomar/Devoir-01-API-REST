package devops.devoir01.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPOutputStream;

@Component
@Order(1)
public class ApiCompressionFilter extends OncePerRequestFilter {

    private String chooseEncoding(String header) {

        if (header == null || header.isBlank())
            return "identity";

        Map<String, Double> preferences = new HashMap<>();

        for (String item : header.toLowerCase(Locale.ROOT).split(",")) {

            String[] parts = item.trim().split("\\s*;\\s*q\\s*=\\s*", 2);

            double q = 1.0;

            if (parts.length == 2) {
                try {
                    q = Double.parseDouble(parts[1]);
                } catch (NumberFormatException e) {
                    continue;
                }
            }

            if (q >= 0 && q <= 1)
                preferences.put(parts[0].trim(), q);
        }

        double wildcard = preferences.getOrDefault("*", -1.0);

        double gzip = preferences.getOrDefault("gzip", wildcard);
        double deflate = preferences.getOrDefault("deflate", wildcard);
        double identity = preferences.getOrDefault(
                "identity", wildcard == 0 ? 0.0 : -1.0);

        if (identity > Math.max(gzip, deflate))
            return "identity";

        if (gzip > 0 && gzip >= deflate)
            return "gzip";

        if (deflate > 0)
            return "deflate";

        return identity == 0 ? null : "identity";
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        if (!request.getMethod().equals("GET")) {
            chain.doFilter(request, response);
            return;
        }

        String encoding = chooseEncoding(
                request.getHeader("Accept-Encoding"));

        if (encoding == null) {
            response.setStatus(406);
            return;
        }

        if (encoding.equals("identity")) {
            chain.doFilter(request, response);
            return;
        }

        ContentCachingResponseWrapper wrapper =
                new ContentCachingResponseWrapper(response);

        chain.doFilter(request, wrapper);

        if (wrapper.getStatus() != 200
                || wrapper.getContentSize() == 0
                || wrapper.containsHeader("Content-Encoding")) {

            wrapper.copyBodyToResponse();
            return;
        }

        byte[] content = wrapper.getContentAsByteArray();

        wrapper.resetBuffer();
        wrapper.setHeader("Content-Encoding", encoding);

        try (DeflaterOutputStream output =
                     encoding.equals("gzip")
                             ? new GZIPOutputStream(wrapper.getOutputStream())
                             : new DeflaterOutputStream(wrapper.getOutputStream())) {

            output.write(content);
        }

        wrapper.copyBodyToResponse();
    }
}