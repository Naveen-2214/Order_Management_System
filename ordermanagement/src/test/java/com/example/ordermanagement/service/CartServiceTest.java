package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.model.Cart;
import com.example.ordermanagement.model.CartItem;
import com.example.ordermanagement.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CartService cartService;

    private Cart cart;
    private CartItem cartItem;

    @BeforeEach
    void setup() {
        cartItem = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.valueOf(50),
                2,
                "img.jpg"
        );

        cart = new Cart();
        cart.setCustomerId("CUS-1");
        cart.setItems(new ArrayList<>());
        cart.setTotalPrice(BigDecimal.ZERO);
    }

    // ---------------- getCart ----------------

    @Test
    void getCart_existingCart_returnCart() {
        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(cart));

        Cart result = cartService.getCart("CUS-1");

        assertNotNull(result);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void getCart_cartNotExists_createNewCart() {
        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.empty());

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(i -> i.getArgument(0));

        Cart result = cartService.getCart("CUS-1");

        assertEquals("CUS-1", result.getCustomerId());
        assertEquals(BigDecimal.ZERO, result.getTotalPrice());
    }

    // ---------------- addToCart ----------------

    @Test
    void addToCart_newProduct_success() {

        // -------- GIVEN --------
        Cart c = new Cart();
        c.setCustomerId("CUS-1");
        c.setItems(new ArrayList<>());
        c.setTotalPrice(BigDecimal.ZERO);

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(c));

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto(
                        "PROD-1",
                        "Apple",
                        "Desc",
                        BigDecimal.valueOf(50),
                        "Fruit",
                        "img.jpg",
                        4.5,
                        10
                ));

        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // -------- WHEN --------
        Cart result = cartService.addToCart("CUS-1", "PROD-1", 2);

        // -------- THEN --------
        assertEquals(1, result.getItems().size());
        assertEquals("PROD-1", result.getItems().get(0).getProductId());
        assertEquals(2, result.getItems().get(0).getQuantity());

        // ✅ BigDecimal-safe assertion (Sonar approved)
        assertEquals(
                0,
                BigDecimal.valueOf(120).compareTo(result.getTotalPrice())
        );

        verify(productService).getProductById("PROD-1");
        verify(cartRepository).save(any(Cart.class));
    }


    @Test
    void addToCart_existingProduct_increaseQuantity() {
        cart.getItems().add(cartItem);

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(cart));

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto(
                        "PROD-1", "Apple", "", BigDecimal.valueOf(50),
                        "", "", 0, 10
                ));

        when(cartRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Cart result = cartService.addToCart("CUS-1", "PROD-1", 1);

        assertEquals(3, result.getItems().get(0).getQuantity());
    }

    // ---------------- decreaseQuantity ----------------

    @Test
    void decreaseQuantity_cartNotFound_shouldThrowException() {

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.empty());

        RuntimeException ex =
                assertThrows(
                        RuntimeException.class,
                        () -> cartService.decreaseQuantity("CUS-1", "PROD-1", 1)
                );

        assertEquals("Cart not found", ex.getMessage());
    }

    @Test
    void decreaseQuantity_quantityGreaterThanOne_shouldDecrease() {

        CartItem item = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.valueOf(50),
                2,
                "img.jpg"
        );

        Cart c = new Cart();
        c.setCustomerId("CUS-1");
        c.setItems(new ArrayList<>(List.of(item)));

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(c));

        when(cartRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Cart result =
                cartService.decreaseQuantity("CUS-1", "PROD-1", 1);

        assertEquals(1, result.getItems().getFirst().getQuantity());
    }

    @Test
    void decreaseQuantity_quantityOne_shouldRemoveItem() {

        CartItem item = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.valueOf(50),
                1,
                "img.jpg"
        );

        Cart c = new Cart();
        c.setCustomerId("CUS-1");
        c.setItems(new ArrayList<>(List.of(item)));

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(c));

        when(cartRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Cart result =
                cartService.decreaseQuantity("CUS-1", "PROD-1", 1);

        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void decreaseQuantity_productNotInCart_shouldDoNothing() {

        CartItem item = new CartItem(
                "PROD-2",
                "Banana",
                BigDecimal.valueOf(30),
                2,
                "img.jpg"
        );

        Cart c = new Cart();
        c.setCustomerId("CUS-1");
        c.setItems(new ArrayList<>(List.of(item)));

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(c));

        when(cartRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Cart result =
                cartService.decreaseQuantity("CUS-1", "PROD-1", 1);

        // unchanged
        assertEquals(1, result.getItems().size());
        assertEquals(2, result.getItems().get(0).getQuantity());
    }

    @Test
    void decreaseQuantity_cartNotFound_throwException() {
        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> cartService.decreaseQuantity("CUS-1", "PROD-1", 1)
        );
    }

    // ---------------- removeFromCart ----------------

    @Test
    void removeFromCart_success() {

        // given
        cart.getItems().add(cartItem);
        cart.setTotalPrice(BigDecimal.valueOf(120)); // 100 + shipping

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Cart result = cartService.removeFromCart("CUS-1", "PROD-1");

        // then
        assertTrue(result.getItems().isEmpty());

        // ✅ FIXED ASSERTION (scale-safe)
        assertEquals(
                0,
                BigDecimal.valueOf(20).compareTo(result.getTotalPrice())
        );

        verify(cartRepository).save(any(Cart.class));
    }


    // ---------------- clearCart ----------------

    @Test
    void clearCart_shouldClearItemsAndResetTotal() {
        cart.getItems().add(cartItem);
        cart.setTotalPrice(BigDecimal.valueOf(120));

        when(cartRepository.findByCustomerId("CUS-1"))
                .thenReturn(Optional.of(cart));

        when(cartRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        cartService.clearCart("CUS-1");

        assertTrue(cart.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, cart.getTotalPrice());
    }
}
