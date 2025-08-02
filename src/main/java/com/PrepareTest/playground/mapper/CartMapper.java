package com.PrepareTest.playground.mapper;

import com.PrepareTest.playground.dto.CartDto;
import com.PrepareTest.playground.dto.CartItemDto;
import com.PrepareTest.playground.entity.Cart;
import com.PrepareTest.playground.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    CartDto toDto(Cart cart);

    @Mapping(target = "totalPrice", expression = "java(cartItem.getTotalPrice())")
    CartItemDto toDto(CartItem cartItem);
}
