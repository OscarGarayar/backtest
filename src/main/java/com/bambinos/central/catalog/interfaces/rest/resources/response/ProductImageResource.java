package com.bambinos.central.catalog.interfaces.rest.resources.response;

public record ProductImageResource(
        Long id,
        String url,
        String type,
        int position
) {
}
