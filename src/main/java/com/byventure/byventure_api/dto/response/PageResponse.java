package com.byventure.byventure_api.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Стабильный контракт постраничного ответа: не зависит от внутреннего
 * формата Spring Data Page и не ломается при обновлении Spring.
 */
public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }
}
