package com.bambinos.central.catalog.domain.model.entities;

import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;


@Getter
@Entity
public class Category extends AuditableModel {
    @Column(nullable = false, unique = true)
    private String name;
    @ManyToOne
    private Category parent;

    protected Category(){}

    public Category(String name, Category parent){
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        int depth = 1;
        Category current = parent;
        while(current != null){
            depth++;
            if(depth > 3) throw new IllegalArgumentException("Category depth cannot exceed 3 levels");
            current = current.getParent();
        }
        this.name = name;
        this.parent = parent;
    }

}
