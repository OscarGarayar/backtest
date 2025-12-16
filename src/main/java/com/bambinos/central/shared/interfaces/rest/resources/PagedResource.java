package com.bambinos.central.shared.interfaces.rest.resources;

import java.util.List;

public record PagedResource<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}

