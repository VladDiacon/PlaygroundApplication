package com.PrepareTest.playground.service;

import com.PrepareTest.playground.dto.CartDto;
import com.PrepareTest.playground.dto.CartItemDto;
import com.PrepareTest.playground.entity.Cart;
import com.PrepareTest.playground.entity.CartItem;
import com.PrepareTest.playground.entity.Product;
import com.PrepareTest.playground.exception.CartNotFoundException;
import com.PrepareTest.playground.exception.ProductNotFoundException;
import com.PrepareTest.playground.mapper.CartMapper;
import com.PrepareTest.playground.repository.CartRepository;
import com.PrepareTest.playground.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartMapper cartMapper;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private Cart cart;

    @InjectMocks
    private CartService target;

    @Test
    void createCart_whenCalled_thenReturnCartDto() {
        var cart = new Cart();
        var cartDto = new CartDto();
        when(cartMapper.toDto(any(Cart.class))).thenReturn(cartDto);

        var result = target.createCart();

        assertThat(result).isEqualTo(cartDto);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void addToCart_whenCartAndProductExist_thenReturnCartItemDto() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        var product = new Product();
        var cartItem = new CartItem();
        var cartItemDto = new CartItemDto();

        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));
        when(productRepository.findById(anyLong())).thenReturn(Optional.of(product));
        when(cart.addItem(product)).thenReturn(cartItem);
        when(cartMapper.toDto(cartItem)).thenReturn(cartItemDto);

        var result = target.addToCart(cartId, productId);

        assertThat(result).isEqualTo(cartItemDto);
        verify(cartRepository).save(cart);
    }

    @Test
    void addToCart_whenCartNotFound_thenThrowCartNotFoundException() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.addToCart(cartId, productId))
                .isInstanceOf(CartNotFoundException.class);
    }

    @Test
    void addToCart_whenProductNotFound_thenThrowProductNotFoundException() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));
        when(productRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.addToCart(cartId, productId))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void getCart_whenCartExists_thenReturnCartDto() {
        var cartId = UUID.randomUUID();
        var cartDto = new CartDto();
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));
        when(cartMapper.toDto(any(Cart.class))).thenReturn(cartDto);

        var result = target.getCart(cartId);

        assertThat(result).isEqualTo(cartDto);
    }

    @Test
    void getCart_whenCartNotFound_thenThrowCartNotFoundException() {
        var cartId = UUID.randomUUID();
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.getCart(cartId))
                .isInstanceOf(CartNotFoundException.class);
    }

    @Test
    void updateItem_whenCartAndItemExist_thenReturnCartItemDto() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        var quantity = 5;
        var cartItem = new CartItem();
        var cartItemDto = new CartItemDto();

        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));
        when(cart.getItem(productId)).thenReturn(cartItem);
        when(cartMapper.toDto(any(CartItem.class))).thenReturn(cartItemDto);

        var result = target.updateItem(cartId, productId, quantity);

        assertThat(result).isEqualTo(cartItemDto);
        verify(cartRepository).save(cart);
    }

    @Test
    void updateItem_whenCartNotFound_thenThrowCartNotFoundException() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        var quantity = 5;
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.updateItem(cartId, productId, quantity))
                .isInstanceOf(CartNotFoundException.class);
    }

    @Test
    void updateItem_whenItemNotFound_thenThrowProductNotFoundException() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        var quantity = 5;
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));
        when(cart.getItem(productId)).thenReturn(null);

        assertThatThrownBy(() -> target.updateItem(cartId, productId, quantity))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void removeItem_whenCartExists_thenRemoveItem() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));

        target.removeItem(cartId, productId);

        verify(cartRepository).save(cart);
    }

    @Test
    void removeItem_whenCartNotFound_thenThrowCartNotFoundException() {
        var cartId = UUID.randomUUID();
        var productId = 1L;
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.removeItem(cartId, productId))
                .isInstanceOf(CartNotFoundException.class);
    }

    @Test
    void clearCart_whenCartExists_thenClearCart() {
        var cartId = UUID.randomUUID();
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.of(cart));

        target.clearCart(cartId);

        verify(cartRepository).save(cart);
    }

    @Test
    void clearCart_whenCartNotFound_thenThrowCartNotFoundException() {
        var cartId = UUID.randomUUID();
        when(cartRepository.getCartWithItems(any(UUID.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> target.clearCart(cartId))
                .isInstanceOf(CartNotFoundException.class);
    }
}