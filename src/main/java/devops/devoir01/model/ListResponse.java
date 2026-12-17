package devops.devoir01.model;

import org.springframework.data.domain.Page;
import java.util.List;

public record ListResponse<T>(
    List<T> data,
    long total,
    int page,
    int limit
) {
    public static <T> ListResponse<T> from(Page<T> result) {
        return new ListResponse<>(
            result.getContent(), result.getTotalElements(),
            result.getNumber(), result.getSize()
        );
    }
}
