package com.PrepareTest.playground.controller;

import com.PrepareTest.playground.dto.ProductDto;
import com.PrepareTest.playground.entity.Category;
import com.PrepareTest.playground.entity.Product;
import com.PrepareTest.playground.mapper.ProductMapper;
import com.PrepareTest.playground.repository.CategoryRepository;
import com.PrepareTest.playground.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductController target;

    @Test
    void getAllProducts_whenNoCategoryId_thenReturnAllProducts() {
        var products = List.of(createProduct(1L), createProduct(2L));
        var productDtos = List.of(createProductDto(1L), createProductDto(2L));

        when(productRepository.findAll()).thenReturn(products);
        when(productMapper.toDto(any())).thenReturn(productDtos.get(0), productDtos.get(1));

        var result = target.getAllProducts(null);

        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyElementsOf(productDtos);
    }

    @Test
    void getAllProducts_whenCategoryIdProvided_thenReturnFilteredProducts() {
        var categoryId = (byte) 1;
        var products = List.of(createProduct(1L));
        var productDtos = List.of(createProductDto(1L));

        when(productRepository.findByCategoryId(any())).thenReturn(products);
        when(productMapper.toDto(any())).thenReturn(productDtos.get(0));

        var result = target.getAllProducts(categoryId);

        assertThat(result).hasSize(1);
        assertThat(result).containsExactlyElementsOf(productDtos);
        verify(productRepository, never()).findAll();
    }

    @Test
    void createProduct_whenValidData_thenReturnCreatedProduct() {
        var productDto = createProductDto(null);
        var category = createCategory();
        var product = createProduct(null);
        var uriBuilder = UriComponentsBuilder.newInstance();

        when(categoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(productMapper.toEntity(any())).thenReturn(product);
        when(productRepository.save(any())).thenAnswer(invocation -> {
            var savedProduct = (Product) invocation.getArgument(0);
            savedProduct.setId(1L);
            return savedProduct;
        });

        var result = target.createProduct(productDto, uriBuilder);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getId()).isEqualTo(1L);
        verify(productRepository).save(any());
    }

    @Test
    void createProduct_whenCategoryNotFound_thenReturnBadRequest() {
        var productDto = createProductDto(null);
        var uriBuilder = UriComponentsBuilder.newInstance();

        when(categoryRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.createProduct(productDto, uriBuilder);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProduct_whenValidData_thenReturnUpdatedProduct() {
        var productId = 1L;
        var productDto = createProductDto(productId);
        var category = createCategory();
        var product = createProduct(productId);

        when(categoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(productRepository.findById(any())).thenReturn(Optional.of(product));

        var result = target.updateProduct(productId, productDto);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getId()).isEqualTo(productId);
        verify(productMapper).update(any(), any());
        verify(productRepository).save(any());
    }

    @Test
    void updateProduct_whenCategoryNotFound_thenReturnBadRequest() {
        var productId = 1L;
        var productDto = createProductDto(productId);

        when(categoryRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.updateProduct(productId, productDto);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(productRepository, never()).findById(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProduct_whenProductNotFound_thenReturnNotFound() {
        var productId = 1L;
        var productDto = createProductDto(productId);
        var category = createCategory();

        when(categoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(productRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.updateProduct(productId, productDto);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteProduct_whenProductExists_thenReturnNoContent() {
        var productId = 1L;
        var product = createProduct(productId);

        when(productRepository.findById(any())).thenReturn(Optional.of(product));

        var result = target.deleteProduct(productId);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(productRepository).delete(any());
    }

    @Test
    void deleteProduct_whenProductNotFound_thenReturnNotFound() {
        var productId = 1L;

        when(productRepository.findById(any())).thenReturn(Optional.empty());

        var result = target.deleteProduct(productId);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(productRepository, never()).delete(any());
    }

    private Product createProduct(Long id) {
        var product = new Product();
        product.setId(id);
        product.setName("Test Product");
        return product;
    }

    private ProductDto createProductDto(Long id) {
        var dto = new ProductDto();
        dto.setId(id);
        dto.setName("Test Product");
        dto.setCategoryId((byte) 1);
        return dto;
    }

    private Category createCategory() {
        var category = new Category();
        category.setId((byte) 1);
        category.setName("Test Category");
        return category;
    }
}