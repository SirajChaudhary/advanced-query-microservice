package com.example.advancedquery.repository;

import com.example.advancedquery.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/*
=====================================================
REPOSITORY: CATEGORY REPOSITORY
=====================================================
*/
public interface CategoryRepository extends JpaRepository<Category, Long> {
}