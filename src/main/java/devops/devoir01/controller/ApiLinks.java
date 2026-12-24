package devops.devoir01.controller;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import devops.devoir01.model.*;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class ApiLinks implements ResponseBodyAdvice<Object> {

    record Link(String href, String method) {}

    record LinkedResource(
            @JsonUnwrapped Object resource,
            Map<String, Link> _links) {}

    @Override
    public boolean supports(
            MethodParameter returnType,
            Class<? extends HttpMessageConverter<?>> converterType) {

        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType contentType,
            Class<? extends HttpMessageConverter<?>> converterType,
            ServerHttpRequest request,
            ServerHttpResponse response) {

        String path = request.getURI().getPath();

        String prefix = path.startsWith("/v1/") ? "/v1" : "";

        if (body instanceof UserFull user) {
            return userLinks(user, prefix);
        }

        if (body instanceof ModelResponse model) {
            return modelLinks(model, prefix);
        }

        if (body instanceof EvaluationResponse evaluation) {
            return evaluationLinks(evaluation, prefix);
        }

        if (body instanceof ListResponse<?> list) {
            return listLinks(list, request, prefix);
        }

        return body;
    }

    private LinkedResource userLinks(UserFull user, String prefix) {

        String url = prefix + "/user/" + user.getId();

        Map<String, Link> links = new LinkedHashMap<>();

        links.put("self", new Link(url, "GET"));
        links.put("models", new Link(url + "/model", "GET"));
        links.put("evaluations", new Link(url + "/evaluation", "GET"));
        links.put("update", new Link(url, "PATCH"));
        links.put("delete", new Link(url, "DELETE"));

        return new LinkedResource(user, links);
    }
    private LinkedResource modelLinks(ModelResponse model, String prefix) {

        String url = prefix + "/model/" + model.id();
        String owner = prefix + "/user/" + model.owner().id();

        Map<String, Link> links = new LinkedHashMap<>();

        links.put("self", new Link(url, "GET"));
        links.put("owner", new Link(owner, "GET"));
        links.put("evaluations", new Link(url + "/evaluation", "GET"));
        links.put("update", new Link(url, "PATCH"));
        links.put("delete", new Link(url, "DELETE"));

        return new LinkedResource(model, links);
    }
    private LinkedResource evaluationLinks(
            EvaluationResponse evaluation, String prefix) {

        String url = prefix + "/evaluation/" + evaluation.id();
        String author = prefix + "/user/" + evaluation.author().id();
        String model = prefix + "/model/" + evaluation.model();

        Map<String, Link> links = new LinkedHashMap<>();

        links.put("author", new Link(author, "GET"));
        links.put("model", new Link(model, "GET"));
        links.put("delete", new Link(url, "DELETE"));

        return new LinkedResource(evaluation, links);
    }
    private LinkedResource listLinks(
            ListResponse<?> list,
            ServerHttpRequest request,
            String prefix) {

        Map<String, Link> links = new LinkedHashMap<>();

        UriComponentsBuilder url =
                UriComponentsBuilder.fromUri(request.getURI());

        links.put("self", new Link(request.getURI().toString(), "GET"));

        String offset = url.build(true)
                .getQueryParams().getFirst("offset");

        boolean byOffset = offset != null && !offset.isBlank()
                && request.getURI().getPath().equals(prefix + "/model");

        String parameter = byOffset ? "offset" : "page";

        long position = byOffset
                ? Long.parseLong(UriUtils.decode(offset, StandardCharsets.UTF_8))
                : list.page();

        int step = byOffset ? list.limit() : 1;

        long start = byOffset
                ? position
                : position * list.limit();

        if (position > 0) {

            String previous = url.cloneBuilder()
                    .replaceQueryParam(parameter, Math.max(0, position - step))
                    .build(true).toUriString();

            links.put("previous", new Link(previous, "GET"));
        }

        if (start + list.limit() < list.total()) {

            String next = url.cloneBuilder()
                    .replaceQueryParam(parameter, position + step)
                    .build(true).toUriString();

            links.put("next", new Link(next, "GET"));
        }

        List<Object> data = new ArrayList<>();

        for (Object item : list.data()) {

            if (item instanceof UserPreview user) {

                String href = prefix + "/user/" + user.id();

                data.add(new LinkedResource(user,
                        Map.of("self", new Link(href, "GET"))));

            } else if (item instanceof ModelPreview model) {

                String href = prefix + "/model/" + model.id();

                data.add(new LinkedResource(model,
                        Map.of("self", new Link(href, "GET"))));

            } else if (item instanceof EvaluationResponse evaluation) {

                data.add(evaluationLinks(evaluation, prefix));

            } else if (item instanceof String tag) {

                String href = prefix + "/tag/"
                        + UriUtils.encodePathSegment(tag, StandardCharsets.UTF_8)
                        + "/model";

                links.put("tag" + data.size(), new Link(href, "GET"));

                data.add(tag);

            } else {
                data.add(item);
            }
        }

        ListResponse<Object> result = new ListResponse<>(
                data, list.total(), list.page(), list.limit());

        return new LinkedResource(result, links);
    }
}
