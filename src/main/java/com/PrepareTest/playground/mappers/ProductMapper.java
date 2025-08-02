package com.PrepareTest.playground.mappers;

import com.PrepareTest.playground.dto.ProductDto;
import com.PrepareTest.playground.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring" )
public interface ProductMapper {

    @Mapping(target = "categoryId" , source = "category.id")
    ProductDto toDto(Product product);
    Product toEntity(ProductDto productDto );

    @Mapping(target = "id",ignore = true)
    void update(ProductDto  productDto, @MappingTarget Product product);
}

