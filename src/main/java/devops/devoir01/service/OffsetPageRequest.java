package devops.devoir01.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public class OffsetPageRequest extends PageRequest {

    private final int offset;

    public OffsetPageRequest(int offset, int limit, Sort sort) {
        super(offset / limit, limit, sort);
        this.offset = offset;
    }

    @Override
    public long getOffset() {
        return offset;
    }
}