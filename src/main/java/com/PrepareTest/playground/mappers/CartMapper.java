package com.PrepareTest.playground.mappers;

import com.PrepareTest.playground.dto.CartDto;
import com.PrepareTest.playground.dto.CartItemDto;
import com.PrepareTest.playground.entities.Cart;
import com.PrepareTest.playground.entities.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    CartDto toDto(Cart cart);

    @Mapping(target = "totalPrice", expression = "java(cartItem.getTotalPrice())")
    CartItemDto toDto(CartItem cartItem);
}
