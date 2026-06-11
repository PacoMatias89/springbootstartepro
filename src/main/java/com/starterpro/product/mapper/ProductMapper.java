package com.starterpro.product.mapper;

import com.starterpro.product.dto.ProductRequest;
import com.starterpro.product.dto.ProductResponse;
import com.starterpro.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * MapStruct mapper — generated at compile time; no reflection at runtime.
 * Keeps entity and DTO concerns isolated (SRP, DIP).
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductResponse toResponse(Product product);

    Product toEntity(ProductRequest request);

    /** Updates an existing entity in-place from the request DTO. */
    void updateEntity(ProductRequest request, @MappingTarget Product product);
}
