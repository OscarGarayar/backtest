package com.bambinos.central.catalog.interfaces.rest.resources.response;

public record CategoryResource(
        Long id,
        String name,
        Long parentId
) {
}
