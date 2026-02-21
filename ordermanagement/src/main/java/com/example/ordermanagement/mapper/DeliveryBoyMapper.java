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

import com.example.ordermanagement.model.DeliveryBoy;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyRequestDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DeliveryBoyMapper {

    static DeliveryBoy toEntity(DeliveryBoyRequestDto deliveryBoyRequestDto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toEntity'");
    }

    static DeliveryBoyResponseDto toResponse(DeliveryBoy deliveryBoy) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toResponse'");
    }
}