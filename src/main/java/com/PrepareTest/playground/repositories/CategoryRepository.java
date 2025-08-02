package com.PrepareTest.playground.repositories;

import com.PrepareTest.playground.entities.Category;
import org.springframework.data.repository.CrudRepository;

public interface CategoryRepository extends CrudRepository<Category, Byte> {
}