package com.blogapp.util;

import com.blogapp.dto.PagedResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public final class PageUtil {

    private PageUtil() {
    }

    public static <T> PagedResponse<T> toPagedResponse(Page<?> page, List<T> content) {
        PagedResponse<T> response = new PagedResponse<>();
        response.setContent(content);
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setLast(page.isLast());
        return response;
    }
}
