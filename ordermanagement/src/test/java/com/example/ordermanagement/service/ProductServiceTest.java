package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.productdto.ProductRequestDto;
import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.exceptionhandler.NoItemInProductsListToAddException;
import com.example.ordermanagement.exceptionhandler.ProductNotFoundException;
import com.example.ordermanagement.exceptionhandler.QuantityNotAvailableException;
import com.example.ordermanagement.mapper.ProductMapper;
import com.example.ordermanagement.model.Product;
import com.example.ordermanagement.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    // -------------------------------------------------
    // addProduct
    // -------------------------------------------------
    @Test
    void addProduct_success() {

        ProductRequestDto request = new ProductRequestDto();
        Product product = new Product();

        try (MockedStatic<ProductMapper> mapper =
                     Mockito.mockStatic(ProductMapper.class)) {

            mapper.when(() -> ProductMapper.toEntity(request))
                    .thenReturn(product);

            mapper.when(() -> ProductMapper.toResponse(any()))
                    .thenReturn(new ProductResponseDto());

            when(productRepository.save(any()))
                    .thenReturn(product);

            ProductResponseDto response =
                    productService.addProduct(request);

            assertNotNull(response);
            verify(productRepository).save(any());
        }
    }

    // -------------------------------------------------
    // addBulkProducts
    // -------------------------------------------------
    @Test
    void addBulkProducts_success() {

        ProductRequestDto req = new ProductRequestDto();

        try (MockedStatic<ProductMapper> mapper =
                     Mockito.mockStatic(ProductMapper.class)) {

            mapper.when(() -> ProductMapper.toEntity(any()))
                    .thenReturn(new Product());

            mapper.when(() -> ProductMapper.toResponse(any()))
                    .thenReturn(new ProductResponseDto());

            when(productRepository.save(any()))
                    .thenReturn(new Product());

            List<ProductResponseDto> result =
                    productService.addBulkProducts(List.of(req));

            assertEquals(1, result.size());
        }
    }

    @Test
    void addBulkProducts_multiplProducts_success() {

        ProductRequestDto req1 = new ProductRequestDto();
        ProductRequestDto req2 = new ProductRequestDto();
        ProductRequestDto req3 = new ProductRequestDto();

        try (MockedStatic<ProductMapper> mapper =
                     Mockito.mockStatic(ProductMapper.class)) {

            mapper.when(() -> ProductMapper.toEntity(any()))
                    .thenReturn(new Product());

            mapper.when(() -> ProductMapper.toResponse(any()))
                    .thenReturn(new ProductResponseDto());

            when(productRepository.save(any()))
                    .thenReturn(new Product());

            List<ProductResponseDto> result =
                    productService.addBulkProducts(List.of(req1, req2, req3));

            assertEquals(3, result.size());
        }
    }

    @Test
    void addBulkProducts_empty_throwException() {

        assertThrows(
                NoItemInProductsListToAddException.class,
                () -> productService.addBulkProducts(Collections.emptyList())
        );
    }

    @Test
    void addBulkProducts_null_throwException() {

        assertThrows(
                NoItemInProductsListToAddException.class,
                () -> productService.addBulkProducts(null)
        );
    }

    // -------------------------------------------------
    // getProductsByPage
    // -------------------------------------------------
    @Test
    void getProductsByPage_searchAndCategory() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findByNameContainingIgnoreCaseAndCategory(
                eq("apple"), eq("fruit"), any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage("apple", "fruit", 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findByNameContainingIgnoreCaseAndCategory(
                eq("apple"), eq("fruit"), any(Pageable.class)
        );
    }

    @Test
    void getProductsByPage_searchAndCategory_blankSearch() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findByCategory(
                eq("fruit"), any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage("  ", "fruit", 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findByCategory(eq("fruit"), any(Pageable.class));
    }

    @Test
    void getProductsByPage_searchOnly() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findByNameContainingIgnoreCase(
                eq("apple"), any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage("apple", "ALL", 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findByNameContainingIgnoreCase(eq("apple"), any(Pageable.class));
    }

    @Test
    void getProductsByPage_searchOnly_nullCategory() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findByNameContainingIgnoreCase(
                eq("apple"), any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage("apple", null, 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findByNameContainingIgnoreCase(eq("apple"), any(Pageable.class));
    }

    @Test
    void getProductsByPage_categoryOnly() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findByCategory(
                eq("fruit"), any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage(null, "fruit", 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findByCategory(eq("fruit"), any(Pageable.class));
    }

    @Test
    void getProductsByPage_noFilters() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findProductsByPagination(any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage(null, "ALL", 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findProductsByPagination(any(Pageable.class));
    }

    @Test
    void getProductsByPage_noFilters_nullCategory() {

        Page<ProductResponseDto> page =
                new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findProductsByPagination(any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage(null, null, 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findProductsByPagination(any(Pageable.class));
    }

    @Test
    void getProductsByPage_multiplePages() {

        List<ProductResponseDto> products = List.of(
                new ProductResponseDto(),
                new ProductResponseDto(),
                new ProductResponseDto()
        );
        Page<ProductResponseDto> page = new PageImpl<>(products);

        when(productRepository.findProductsByPagination(any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result =
                productService.getProductsByPage(null, "ALL", 1, 10);

        assertEquals(3, result.getContent().size());
    }

    // -------------------------------------------------
    // getProductById
    // -------------------------------------------------
    @Test
    void getProductById_success() {

        ProductResponseDto dto = new ProductResponseDto();

        when(productRepository.findProductById("PROD-1"))
                .thenReturn(Optional.of(dto));

        assertNotNull(
                productService.getProductById("PROD-1")
        );
    }

    @Test
    void getProductById_notFound() {

        when(productRepository.findProductById("PROD-X"))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById("PROD-X")
        );
    }

    // -------------------------------------------------
    // changeProductDetails
    // -------------------------------------------------
    @Test
    void changeProductDetails_success() {

        Product productEntity = new Product();
        productEntity.setProductId("PROD-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(productEntity);

        try (MockedStatic<ProductMapper> mapper =
                     Mockito.mockStatic(ProductMapper.class)) {

            mapper.when(() -> ProductMapper.toResponse(any()))
                    .thenReturn(new ProductResponseDto());

            ProductRequestDto request = new ProductRequestDto();
            request.setTitle("Updated Apple");
            request.setDescription("Fresh apple");
            request.setPrice(new java.math.BigDecimal("50.00"));
            request.setCategory("fruit");
            request.setImageUrl("http://example.com/image.jpg");
            request.setRating(4.5);
            request.setQuantity(100);

            ProductResponseDto result = productService.changeProductDetails("PROD-1", request);

            assertNotNull(result);
            verify(mongoTemplate).findAndModify(
                    any(Query.class),
                    any(Update.class),
                    any(FindAndModifyOptions.class),
                    eq(Product.class)
            );
        }
    }

    @Test
    void changeProductDetails_notFound() {

        when(mongoTemplate.findAndModify(
                any(), any(), any(), eq(Product.class)))
                .thenReturn(null);

        ProductRequestDto request = new ProductRequestDto();

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.changeProductDetails("PROD-X", request)
        );
    }

    @Test
    void changeProductDetails_deletedProduct_notFound() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(null);

        ProductRequestDto request = new ProductRequestDto();
        request.setTitle("Updated");

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.changeProductDetails("PROD-1", request)
        );
    }

    // -------------------------------------------------
    // deleteProduct
    // -------------------------------------------------
    @Test
    void deleteProduct_success() {

        Product deletedProduct = new Product();
        deletedProduct.setProductId("PROD-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(deletedProduct);

        Map<String, String> result = productService.deleteProduct("PROD-1");

        assertEquals("Successfully Deleted Product Details", result.get("message"));
        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        );
    }

    @Test
    void deleteProduct_notFound() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(null);

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct("PROD-X")
        );
    }

    @Test
    void deleteProduct_alreadyDeleted_notFound() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(null);

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct("PROD-DEL")
        );
    }

    @Test
    void deleteProduct_validateMessage() {

        Product deletedProduct = new Product();
        deletedProduct.setProductId("PROD-2");
        deletedProduct.setTitle("Banana");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(deletedProduct);

        Map<String, String> result = productService.deleteProduct("PROD-2");

        assertNotNull(result);
        assertTrue(result.containsKey("message"));
        assertEquals("Successfully Deleted Product Details", result.get("message"));
    }

    // -------------------------------------------------
    // reduceStock
    // -------------------------------------------------
    @Test
    void reduceStock_success() {

        Product updatedProduct = new Product();
        updatedProduct.setProductId("PROD-1");
        updatedProduct.setQuantity(8);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(updatedProduct);

        // Should not throw
        productService.reduceStock("PROD-1", 2);

        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        );
    }

    @Test
    void reduceStock_reduceByOne_success() {

        Product updatedProduct = new Product();
        updatedProduct.setProductId("PROD-1");
        updatedProduct.setQuantity(9);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(updatedProduct);

        productService.reduceStock("PROD-1", 1);

        verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Product.class));
    }

    @Test
    void reduceStock_insufficient_throw() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(null);

        assertThrows(
                QuantityNotAvailableException.class,
                () -> productService.reduceStock("PROD-1", 5)
        );
    }

    @Test
    void reduceStock_largeQuantity_insufficient() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(null);

        assertThrows(
                QuantityNotAvailableException.class,
                () -> productService.reduceStock("PROD-X", 100)
        );
    }

    // -------------------------------------------------
    // restoreStock
    // -------------------------------------------------
    @Test
    void restoreStock_success() {

        Product updatedProduct = new Product();
        updatedProduct.setProductId("PROD-1");
        updatedProduct.setQuantity(12);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(updatedProduct);

        productService.restoreStock("PROD-1", 3);

        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        );
    }

    @Test
    void restoreStock_restoreOne_success() {

        Product updatedProduct = new Product();
        updatedProduct.setProductId("PROD-1");
        updatedProduct.setQuantity(11);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(updatedProduct);

        productService.restoreStock("PROD-1", 1);

        verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Product.class));
    }

    @Test
    void restoreStock_restoreLargeQuantity_success() {

        Product updatedProduct = new Product();
        updatedProduct.setProductId("PROD-1");
        updatedProduct.setQuantity(150);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(updatedProduct);

        productService.restoreStock("PROD-1", 50);

        verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Product.class));
    }

    @Test
    void restoreStock_multipleCallsSuccess() {

        Product updatedProduct = new Product();
        updatedProduct.setProductId("PROD-1");
        updatedProduct.setQuantity(13);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(updatedProduct);

        productService.restoreStock("PROD-1", 2);
        productService.restoreStock("PROD-1", 1);

        verify(mongoTemplate, org.mockito.Mockito.times(2)).findAndModify(
                any(), any(), any(), eq(Product.class));
    }

    // ===================================================
    // ADDITIONAL COMPREHENSIVE TESTS FOR 100% COVERAGE
    // ===================================================

    @Test
    void getProductById_returnsCorrectResponse() {

        ProductResponseDto dto = new ProductResponseDto();
        dto.setProductId("PROD-APPLE");
        dto.setTitle("Apple");

        when(productRepository.findProductById("PROD-APPLE"))
                .thenReturn(Optional.of(dto));

        ProductResponseDto result = productService.getProductById("PROD-APPLE");

        assertNotNull(result);
        assertEquals("PROD-APPLE", result.getProductId());
        assertEquals("Apple", result.getTitle());
        verify(productRepository).findProductById("PROD-APPLE");
    }

    @Test
    void getProductById_emptyOptional_throwsException() {

        when(productRepository.findProductById("PROD-MISSING"))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById("PROD-MISSING")
        );

        verify(productRepository).findProductById("PROD-MISSING");
    }

    @Test
    void addProduct_generatesUniqueId() {

        ProductRequestDto request = new ProductRequestDto();
        request.setTitle("Orange");

        Product product = new Product();

        try (MockedStatic<ProductMapper> mapper =
                     Mockito.mockStatic(ProductMapper.class)) {

            mapper.when(() -> ProductMapper.toEntity(request))
                    .thenReturn(product);

            mapper.when(() -> ProductMapper.toResponse(any()))
                    .thenReturn(new ProductResponseDto());

            when(productRepository.save(any()))
                    .thenReturn(product);

            ProductResponseDto response = productService.addProduct(request);

            assertNotNull(response);
            assertNotNull(product.getProductId());
            assertTrue(product.getProductId().startsWith("PROD-"));
            verify(productRepository).save(any());
        }
    }

    @Test
    void getProductsByPage_searchBlank_treatsAsNoSearch() {

        Page<ProductResponseDto> page = new PageImpl<>(List.of(new ProductResponseDto()));

        when(productRepository.findByCategory(eq("fruit"), any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result = productService.getProductsByPage("", "fruit", 0, 10);

        assertEquals(1, result.getContent().size());
        verify(productRepository).findByCategory(eq("fruit"), any(Pageable.class));
    }

    @Test
    void getProductsByPage_categoryAllIgnoreCase() {

        Page<ProductResponseDto> page = new PageImpl<>(Collections.emptyList());

        when(productRepository.findProductsByPagination(any(Pageable.class)))
                .thenReturn(page);

        Page<ProductResponseDto> result = productService.getProductsByPage(null, "all", 0, 10);

        assertEquals(0, result.getContent().size());
        verify(productRepository).findProductsByPagination(any(Pageable.class));
    }

    @Test
    void changeProductDetails_updatesAllFields() {

        Product productEntity = new Product();
        productEntity.setProductId("PROD-1");
        productEntity.setTitle("Updated Product");
        productEntity.setQuantity(50);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(productEntity);

        try (MockedStatic<ProductMapper> mapper =
                     Mockito.mockStatic(ProductMapper.class)) {

            ProductResponseDto responseDto = new ProductResponseDto();
            responseDto.setProductId("PROD-1");
            mapper.when(() -> ProductMapper.toResponse(productEntity))
                    .thenReturn(responseDto);

            ProductRequestDto request = new ProductRequestDto();
            request.setTitle("Updated Product");
            request.setQuantity(50);

            ProductResponseDto result = productService.changeProductDetails("PROD-1", request);

            assertNotNull(result);
            verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Product.class));
        }
    }

    @Test
    void deleteProduct_softDelete() {

        Product product = new Product();
        product.setProductId("PROD-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(product);

        Map<String, String> result = productService.deleteProduct("PROD-1");

        assertNotNull(result);
        assertTrue(result.containsKey("message"));
        assertEquals("Successfully Deleted Product Details", result.get("message"));
    }

    @Test
    void reduceStock_exactQuantity() {

        Product product = new Product();
        product.setProductId("PROD-1");
        product.setQuantity(0);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(product);

        productService.reduceStock("PROD-1", 10);

        verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Product.class));
    }

    @Test
    void restoreStock_emptyToFull() {

        Product product = new Product();
        product.setProductId("PROD-1");
        product.setQuantity(100);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Product.class)
        )).thenReturn(product);

        productService.restoreStock("PROD-1", 100);

        verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Product.class));
    }
}

