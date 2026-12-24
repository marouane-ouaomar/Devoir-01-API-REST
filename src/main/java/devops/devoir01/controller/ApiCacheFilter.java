package devops.devoir01.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

import java.io.InputStream;

@Component
public class ApiCacheFilter extends ShallowEtagHeaderFilter {

    public ApiCacheFilter() {
        setWriteWeakETag(true);
    }

    @Override
    protected boolean isEligibleForEtag(
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            InputStream body) {

        if (!super.isEligibleForEtag(request, response, status, body))
            return false;

        response.setHeader("Cache-Control", "private, max-age=60");

        response.addHeader("Vary",
                "Accept, Accept-Language, Accept-Encoding, X-API-Version");

        return true;
    }
}