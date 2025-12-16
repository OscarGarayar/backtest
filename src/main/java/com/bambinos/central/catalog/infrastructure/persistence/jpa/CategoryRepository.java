package com.bambinos.central.catalog.infrastructure.persistence.jpa;

import com.bambinos.central.catalog.domain.model.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByParent(Category parent);
}
