package com.PrepareTest.playground.controller;

import com.PrepareTest.playground.dto.AddItemToCartRequest;
import com.PrepareTest.playground.dto.CartDto;
import com.PrepareTest.playground.dto.CartItemDto;
import com.PrepareTest.playground.dto.CartProductDto;
import com.PrepareTest.playground.dto.UpdateCartItemRequest;
import com.PrepareTest.playground.service.CartService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private CartController target;

    @Test
    void createCart_whenCalled_thenReturnsCreatedCartWithLocation() {
        var cartDto = createCartDto();
        var uriBuilder = UriComponentsBuilder.newInstance();
        when(cartService.createCart()).thenReturn(cartDto);

        var response = target.createCart(uriBuilder);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(cartDto);
        assertThat(response.getHeaders().getLocation().toString()).contains("/carts/" + cartDto.getId());
    }

    private CartDto createCartDto() {
        var cartDto = new CartDto();
        cartDto.setId(UUID.randomUUID());
        return cartDto;
    }

    @Test
    void addToCart_whenValidRequest_thenReturnsCreatedCartItem() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        var request = new AddItemToCartRequest();
        request.setProductId(productId);
        var cartItemDto = createCartItemDto();
        when(cartService.addToCart(any(), any())).thenReturn(cartItemDto);

        var response = target.addToCart(cartId, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(cartItemDto);
    }

    private CartItemDto createCartItemDto() {
        var cartItemDto = new CartItemDto();
        var product = new CartProductDto();
        product.setId(1L);
        cartItemDto.setProduct(product);
        cartItemDto.setQuantity(1);
        return cartItemDto;
    }

    @Test
    void getCart_whenValidCartId_thenReturnsCart() {
        var cartId = UUID.randomUUID();
        var cartDto = createCartDto();
        when(cartService.getCart(any())).thenReturn(cartDto);

        var result = target.getCart(cartId);

        assertThat(result).isEqualTo(cartDto);
    }

    @Test
    void updateItem_whenValidRequest_thenReturnsUpdatedCartItem() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        var quantity = 5;
        var request = new UpdateCartItemRequest();
        request.setQuantity(quantity);
        var cartItemDto = createCartItemDto();
        when(cartService.updateItem(any(), any(), any())).thenReturn(cartItemDto);

        var result = target.updateItem(cartId, productId, request);

        assertThat(result).isEqualTo(cartItemDto);
    }

    @Test
    void removeItem_whenValidIds_thenReturnsNoContent() {
        var cartId = UUID.randomUUID();
        var productId = 1L;

        var response = target.removeItem(cartId, productId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(cartService).removeItem(any(), any());
    }

    @Test
    void clearCart_whenValidCartId_thenReturnsNoContent() {
        var cartId = UUID.randomUUID();

        var response = target.clearCart(cartId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(cartService).clearCart(any());
    }

    @Test
    void handleCartNotFound_whenCalled_thenReturnsNotFoundWithErrorMessage() {
        var response = target.handleCartNotFound();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("error", "Cart not found.");
    }

    @Test
    void handleProductNotFound_whenCalled_thenReturnsBadRequestWithErrorMessage() {
        var response = target.handleProductNotFound();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("error", "Product not found in the cart");
    }
}