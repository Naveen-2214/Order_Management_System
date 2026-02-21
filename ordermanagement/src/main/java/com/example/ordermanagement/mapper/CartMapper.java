/** -----------------------------------------------------------------------------
 * Copyright (c) 2025 Phenom
 *  &copy; 2025 Online Grocery Delivery System
 *  All rights reserved.
 * This file is part of Online Grocery Delivery System
 * Unauthorized copying, modification, or distribution of this file,
 * via any medium is strictly prohibited.
 *  Author : Naveen
 *  Created on : 05.12.2025
 * -----------------------------------------------------------------------------*/

package com.example.ordermanagement.mapper;

import com.example.ordermanagement.dto.cartdto.CartRequestDto;
import com.example.ordermanagement.dto.cartdto.CartResponseDto;
import com.example.ordermanagement.model.Cart;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CartMapper {
    Cart toEntity(CartRequestDto cartRequestDto);

    CartResponseDto toResponse(Cart cart);
}
