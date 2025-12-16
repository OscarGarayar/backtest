package com.bambinos.central.catalog.domain.model.commands;

public record CreateProductCommand(
        String name,
        String description,
        Long categoryId
) {
}
