package com.PrepareTest.playground.repository;

import com.PrepareTest.playground.entity.Category;
import org.springframework.data.repository.CrudRepository;

public interface CategoryRepository extends CrudRepository<Category, Byte> {
}