package com.example.ordermanagement.mapper;

import com.example.ordermanagement.dto.admindto.AdminResponseDto;
import com.example.ordermanagement.model.Admin;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface AdminMapper {
    static AdminResponseDto toResponse(Admin admin) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toResponse'");
    }
}