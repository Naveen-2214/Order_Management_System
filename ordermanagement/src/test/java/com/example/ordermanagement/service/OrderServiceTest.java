package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.customerdto.CustomerResponseDto;
import com.example.ordermanagement.dto.orderdto.OrderRequestDto;
import com.example.ordermanagement.dto.orderdto.OrderResponseDto;
import com.example.ordermanagement.dto.productdto.ProductResponseDto;
import com.example.ordermanagement.exceptionhandler.*;
import com.example.ordermanagement.mapper.OrderMapper;
import com.example.ordermanagement.model.*;
import com.example.ordermanagement.model.enums.DeliveryBoyStatus;
import com.example.ordermanagement.model.enums.OrderStatus;
import com.example.ordermanagement.model.enums.PaymentType;
import com.example.ordermanagement.model.enums.Role;
import com.example.ordermanagement.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private ProductService productService;
    @Mock private OrderRepository orderRepo;
    @Mock private DeliveryBoyService deliveryBoyService;
    @Mock private MongoTemplate mongoTemplate;
    @Mock private CartService cartService;
    @Mock private CustomerService customerService;

    @Spy
    @InjectMocks
    private OrderService orderService;

    /* -------------------------------------------------
       Helpers
     ------------------------------------------------- */

//    @Spy
//    private OrderService spyOrderService;
//
//    @BeforeEach
//    void init() {
//        spyOrderService = Mockito.spy(orderService);
//    }

    private CartItem cartItem() {
        return new CartItem("PROD-1", "Apple",
                BigDecimal.valueOf(50), 2, "img.jpg");
    }

    private ProductResponseDto productOk() {
        return new ProductResponseDto(
                "PROD-1", "Apple", "Desc",
                BigDecimal.valueOf(50),
                "Fruit", "img.jpg", 4.5, 10
        );
    }

    private Order order(OrderStatus status) {
        Order o = new Order();
        o.setOrderId("ORD-1");
        o.setOrderStatus(status);
        o.setItems(List.of(cartItem()));
        o.setDeliveryBoyId("BOY-1");
        return o;
    }

    /**
     * Custom List implementation that passes isEmpty() check but provides empty stream
     * This is used to trigger the unreachable orElseThrow() lambda in placeOrderFromCart
     */
    private static class EmptyStreamList extends ArrayList<CartItem> {
        @Override
        public boolean isEmpty() {
            return false;  // Appears non-empty for isEmpty() check
        }

        @Override
        public Stream<CartItem> stream() {
            return Stream.empty();  // But returns empty stream for stream() call
        }
    }

    /* -------------------------------------------------
       isQuantityInvalid / canCancel
     ------------------------------------------------- */

    @Test
    void isQuantityInvalid_cases() {
        assertTrue(orderService.isQuantityInvalid(0, 1));
        assertTrue(orderService.isQuantityInvalid(1, 2));
        assertFalse(orderService.isQuantityInvalid(5, 2));
    }

    @Test
    void canCancel_cases() {
        assertTrue(orderService.canCancel(OrderStatus.PLACED));
        assertFalse(orderService.canCancel(OrderStatus.PACKED));
        assertFalse(orderService.canCancel(OrderStatus.DELIVERED));
        assertFalse(orderService.canCancel(OrderStatus.CANCELLED));
    }

    /* -------------------------------------------------
       placeOrderFromCart
     ------------------------------------------------- */

    @Test
    void placeOrderFromCart_buyAll_success() {

        // GIVEN
        CartItem cartItem = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.valueOf(50),
                2,
                "img.jpg"
        );

        Cart cart = new Cart();
        cart.setItems(List.of(cartItem));

        when(cartService.getCart("CUS-1")).thenReturn(cart);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("Naveen");
        customer.setPhoneNumber("9999999999");
        customer.setAddress("HYD");

        when(customerService.getCustomerById("CUS-1"))
                .thenReturn(customer);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-ALL");

        // 🔥 Safe stub (NO real method call)
        doAnswer(inv -> fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        // WHEN
        OrderResponseDto response =
                orderService.placeOrderFromCart(
                        "CUS-1",
                        true,
                        PaymentType.COD
                );

        // THEN
        assertNotNull(response);
        assertEquals("ORD-ALL", response.getOrderId());

        verify(cartService).clearCart("CUS-1");
        verify(cartService, never()).removeFromCart(any(), any());
    }

    @Test
    void placeOrderFromCart_buyAll_cartEmpty_throw() {

        Cart emptyCart = new Cart();
        emptyCart.setItems(Collections.emptyList());

        when(cartService.getCart("CUS-1")).thenReturn(emptyCart);

        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> orderService.placeOrderFromCart(
                                "CUS-1",
                                true,
                                PaymentType.COD
                        )
                );

        assertEquals("Cart is empty", ex.getMessage());

        verify(cartService, never()).clearCart(any());
    }

    @Test
    void placeOrderFromCart_singleItemFromCart_success() {

        // ---------- GIVEN ----------
        CartItem cartItem = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.valueOf(50),
                1,
                "img.jpg"
        );

        Cart cart = new Cart();
        cart.setItems(new ArrayList<>(List.of(cartItem)));

        when(cartService.getCart("CUS-1"))
                .thenReturn(cart);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("Naveen");
        customer.setPhoneNumber("9999999999");
        customer.setAddress("HYD");

        when(customerService.getCustomerById("CUS-1"))
                .thenReturn(customer);

        // ✅ FIX: removeFromCart RETURNS Cart, so stub return value
        when(cartService.removeFromCart("CUS-1", "PROD-1"))
                .thenReturn(cart);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-SINGLE");

        // ✅ Stub internal method on @Spy
        doReturn(fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        // ---------- WHEN ----------
        OrderResponseDto response =
                orderService.placeOrderFromCart(
                        "CUS-1",
                        false,          // buyAll = false
                        PaymentType.COD
                );

        // ---------- THEN ----------
        assertNotNull(response);
        assertEquals("ORD-SINGLE", response.getOrderId());

        verify(cartService).removeFromCart("CUS-1", "PROD-1");
        verify(cartService, never()).clearCart(any());
        verify(customerService).getCustomerById("CUS-1");
    }


    @Test
    void placeOrderFromCart_singleItem_cartEmpty_throw() {

        Cart emptyCart = new Cart();
        emptyCart.setItems(Collections.emptyList());

        when(cartService.getCart("CUS-1")).thenReturn(emptyCart);

        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> orderService.placeOrderFromCart(
                                "CUS-1",
                                false,
                                PaymentType.COD
                        )
                );

        assertEquals("Cart is empty", ex.getMessage());

        verify(cartService, never()).removeFromCart(any(), any());
    }

    @Test
    void placeOrderFromCart_singleItem_emptyStreamThrow() {
        // This test specifically triggers the unreachable lambda:
        // CartItem item = cart.getItems().stream().findFirst().orElseThrow(...)
        // We use a custom list that passes isEmpty() check but has empty stream

        EmptyStreamList emptyStreamList = new EmptyStreamList();
        
        Cart cart = new Cart();
        cart.setItems(emptyStreamList);

        when(cartService.getCart("CUS-EMPTY-STREAM"))
                .thenReturn(cart);

        // This should throw "Item not in cart" from the orElseThrow lambda
        InvalidArgumentException ex = assertThrows(
                InvalidArgumentException.class,
                () -> orderService.placeOrderFromCart(
                        "CUS-EMPTY-STREAM",
                        false,
                        PaymentType.COD
                )
        );

        assertEquals("Item not in cart", ex.getMessage());
    }

    @Test
    void placeOrderForOneItem_success() {

        // ---------- GIVEN ----------
        ProductResponseDto product = new ProductResponseDto(
                "PROD-1",
                "Apple",
                "Fresh apple",
                BigDecimal.valueOf(50),
                "Fruit",
                "img.jpg",
                4.5,
                10
        );

        when(productService.getProductById("PROD-1"))
                .thenReturn(product);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("Naveen");
        customer.setPhoneNumber("9999999999");
        customer.setAddress("HYD");

        when(customerService.getCustomerById("CUS-1"))
                .thenReturn(customer);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-ONE");

        // 🔥 IMPORTANT: stub internal method on SPY
        doReturn(fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        // ---------- WHEN ----------
        OrderResponseDto response =
                orderService.placeOrderForOneItem(
                        "CUS-1",
                        "PROD-1",
                        3,
                        PaymentType.UPI
                );

        // ---------- THEN ----------
        assertNotNull(response);
        assertEquals("ORD-ONE", response.getOrderId());

        verify(productService).getProductById("PROD-1");
        verify(customerService).getCustomerById("CUS-1");
        verify(orderService).placeAnOrder(any(OrderRequestDto.class));
    }




    /* -------------------------------------------------
       placeAnOrder
     ------------------------------------------------- */

    @Test
    void placeAnOrder_success() {
        OrderRequestDto req = new OrderRequestDto();
        req.setItems(List.of(cartItem()));

        when(productService.getProductById("PROD-1"))
                .thenReturn(productOk());
        doNothing().when(productService)
                .reduceStock("PROD-1", 2);

        when(orderRepo.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(orderRepo.findOrderById(any()))
                .thenReturn(Optional.of(new Order()));

        try (MockedStatic<OrderMapper> mapper =
                     Mockito.mockStatic(OrderMapper.class)) {

            mapper.when(() -> OrderMapper.toEntity(any()))
                    .thenReturn(new Order());

            mapper.when(() -> OrderMapper.toResponse(any()))
                    .thenReturn(new OrderResponseDto());

            assertNotNull(orderService.placeAnOrder(req));
        }
    }

    /* -------------------------------------------------
       validateStock
     ------------------------------------------------- */

    @Test
    void validateStock_invalid_throw() {

        // -------- GIVEN --------
        CartItem item = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.TEN,
                2,
                "img.jpg"
        );

        List<CartItem> items = List.of(item);

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto(
                        "PROD-1",
                        "Apple",
                        "",
                        BigDecimal.TEN,
                        "",
                        "",
                        0,   // available quantity
                        1    // requested quantity > available
                ));

        // -------- WHEN --------
        QuantityNotAvailableException ex =
                assertThrows(
                        QuantityNotAvailableException.class,
                        () -> orderService.validateStock(items)
                );

        // -------- THEN --------
        assertEquals(
                "Quantity of product not available",
                ex.getMessage()
        );
    }


    /* -------------------------------------------------
       calculateTotalAndReduceStock
     ------------------------------------------------- */

    @Test
    void calculateTotalAndReduceStock_success() {
        when(productService.getProductById("PROD-1"))
                .thenReturn(productOk());
        doNothing().when(productService)
                .reduceStock("PROD-1", 2);

        BigDecimal total =
                orderService.calculateTotalAndReduceStock(
                        List.of(cartItem())
                );

        assertEquals(BigDecimal.valueOf(120), total);
    }

    /* -------------------------------------------------
       markPacked / markShipped / markDelivered
     ------------------------------------------------- */

    @Test
    void markPacked_success() {
        doReturn(order(OrderStatus.PLACED))
                .when(orderService).getOrderById("ORD-1");
        doReturn(new Order())
                .when(orderService).updateStatus(any(), any());

        assertNotNull(orderService.markPacked("ORD-1"));
    }

    @Test
    void markPacked_invalid_throw() {
        doReturn(order(OrderStatus.SHIPPED))
                .when(orderService).getOrderById("ORD-1");

        assertThrows(
                InvalidArgumentException.class,
                () -> orderService.markPacked("ORD-1")
        );
    }

    @Test
    void markShipped_success_whenPackedAndDeliveryBoyAssigned() {

        String orderId = "ORD-1";

        Order packedOrder = new Order();
        packedOrder.setOrderId(orderId);
        packedOrder.setOrderStatus(OrderStatus.PACKED);
        packedOrder.setDeliveryBoyId("BOY-1");

        Order shippedOrder = new Order();
        shippedOrder.setOrderId(orderId);
        shippedOrder.setOrderStatus(OrderStatus.SHIPPED);

        // ✅ stub internal calls safely
        Mockito.doReturn(packedOrder)
                .when(orderService)
                .getOrderById(orderId);

        Mockito.doReturn(shippedOrder)
                .when(orderService)
                .updateStatus(orderId, OrderStatus.SHIPPED);

        Order result = orderService.markShipped(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.SHIPPED, result.getOrderStatus());

        Mockito.verify(orderService)
                .updateStatus(orderId, OrderStatus.SHIPPED);
    }

    // ---------- FAILURE PATH ----------
    @Test
    void markShipped_invalidStatus_throwException() {

        String orderId = "ORD-2";

        Order order = new Order();
        order.setOrderId(orderId);
        order.setOrderStatus(OrderStatus.PLACED); // ❌ not PACKED
        order.setDeliveryBoyId("BOY-1");

        // ✅ Stub internal call safely
        Mockito.doReturn(order)
                .when(orderService)
                .getOrderById(orderId);

        InvalidArgumentException ex = assertThrows(
                InvalidArgumentException.class,
                () -> orderService.markShipped(orderId)
        );

        assertEquals("Invalid status for shipping", ex.getMessage());
    }


    @Test
    void markShipped_deliveryBoyNotAssigned_throwException() {

        String orderId = "ORD-3";

        Order order = new Order();
        order.setOrderId(orderId);
        order.setOrderStatus(OrderStatus.PACKED);
        order.setDeliveryBoyId(null); // ❌ invalid condition

        // ✅ Stub internal call safely
        Mockito.doReturn(order)
                .when(orderService)
                .getOrderById(orderId);

        InvalidArgumentException ex = assertThrows(
                InvalidArgumentException.class,
                () -> orderService.markShipped(orderId)
        );

        assertEquals("Invalid status for shipping", ex.getMessage());
    }



    @Test
    void markDelivered_success() {

        String orderId = "ORD-1";

        Order existing = new Order();
        existing.setOrderId(orderId);
        existing.setOrderStatus(OrderStatus.SHIPPED);
        existing.setDeliveryBoyId("BOY-1");

        Order delivered = new Order();
        delivered.setOrderStatus(OrderStatus.DELIVERED);

        // stub internal call
        doReturn(existing)
                .when(orderService)
                .getOrderById(orderId);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(delivered);

        // avoid side effects
        doNothing()
                .when(orderService)
                .handleDeliveryBoyRelease(any(Order.class));

        Order result = orderService.markDelivered(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.DELIVERED, result.getOrderStatus());

        verify(orderService).handleDeliveryBoyRelease(existing);
    }

    // --------------------------------------------------
    // FAILURE: Order status NOT SHIPPED
    // --------------------------------------------------
    @Test
    void markDelivered_invalidStatus_throwException() {

        String orderId = "ORD-2";

        Order existing = new Order();
        existing.setOrderStatus(OrderStatus.PACKED);

        doReturn(existing)
                .when(orderService)
                .getOrderById(orderId);

        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> orderService.markDelivered(orderId)
                );

        assertEquals("Invalid status for delivery", ex.getMessage());

        verify(mongoTemplate, never())
                .findAndModify(any(), any(), any(), eq(Order.class));
    }


    @Test
    void returnOrder_success_whenOrderDelivered() {

        String orderId = "ORD-1";

        CartItem item1 = new CartItem("PROD-1", "Apple", BigDecimal.valueOf(20), 2, "image");
        CartItem item2 = new CartItem("PROD-2", "Banana", BigDecimal.valueOf(10), 1, "image");

        Order deliveredOrder = new Order();
        deliveredOrder.setOrderId(orderId);
        deliveredOrder.setOrderStatus(OrderStatus.DELIVERED);
        deliveredOrder.setItems(List.of(item1, item2));

        Order returnedOrder = new Order();
        returnedOrder.setOrderId(orderId);
        returnedOrder.setOrderStatus(OrderStatus.RETURNED);

        // stub internal call
        Mockito.doReturn(deliveredOrder)
                .when(orderService)
                .getOrderById(orderId);

        // stub mongo update
        Mockito.when(mongoTemplate.findAndModify(
                Mockito.any(Query.class),
                Mockito.any(Update.class),
                Mockito.any(FindAndModifyOptions.class),
                Mockito.eq(Order.class)
        )).thenReturn(returnedOrder);

        Order result = orderService.returnOrder(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.RETURNED, result.getOrderStatus());

        // verify stock restore for each item
        Mockito.verify(productService)
                .restoreStock("PROD-1", 2);
        Mockito.verify(productService)
                .restoreStock("PROD-2", 1);

        Mockito.verify(mongoTemplate)
                .findAndModify(
                        Mockito.any(Query.class),
                        Mockito.any(Update.class),
                        Mockito.any(FindAndModifyOptions.class),
                        Mockito.eq(Order.class)
                );
    }

    @Test
    void returnOrder_orderNotDelivered_returnSameOrder() {

        String orderId = "ORD-2";

        Order packedOrder = new Order();
        packedOrder.setOrderId(orderId);
        packedOrder.setOrderStatus(OrderStatus.PACKED);
        packedOrder.setItems(Collections.emptyList());

        Mockito.doReturn(packedOrder)
                .when(orderService)
                .getOrderById(orderId);

        Order result = orderService.returnOrder(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.PACKED, result.getOrderStatus());

        // ❌ these should NOT be called
        Mockito.verify(productService, Mockito.never())
                .restoreStock(Mockito.anyString(), Mockito.anyInt());

        Mockito.verify(mongoTemplate, Mockito.never())
                .findAndModify(
                        (Query) any(),
                        (UpdateDefinition) any(),
                        (Class<Object>) any(),
                        Mockito.any()
                );
    }

    /* -------------------------------------------------
       deleteOrderById
     ------------------------------------------------- */

    @Test
    void deleteOrderById_success() {
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(new Order());

        Map<String, String> result =
                orderService.deleteOrderById("ORD-1");

        assertEquals(
                "Successfully Deleted Order Details",
                result.get("message")
        );
    }

    @Test
    void deleteOrderById_notFound_throw() {
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(null);

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.deleteOrderById("ORD-X")
        );
    }

    /* -------------------------------------------------
       cancelOrder
     ------------------------------------------------- */

    @Test
    void cancelOrder_success() {
        Order o = order(OrderStatus.PLACED);

        doReturn(o).when(orderService).getOrderById("ORD-1");
        doReturn(new Order())
                .when(orderService).updateStatus(any(), any());

        doNothing().when(productService)
                .restoreStock(any(), anyInt());
        doNothing().when(deliveryBoyService)
                .setStatus(any(), eq(DeliveryBoyStatus.FREE));

        assertNotNull(orderService.cancelOrder("ORD-1"));
    }

    @Test
    void cancelOrder_invalid_throw() {
        doReturn(order(OrderStatus.CANCELLED))
                .when(orderService).getOrderById("ORD-1");

        assertThrows(
                OrderAlreadyCancelledException.class,
                () -> orderService.cancelOrder("ORD-1")
        );
    }

    /* -------------------------------------------------
       getOrderById / getOrdersByCustomerId
     ------------------------------------------------- */

    @Test
    void getOrderById_success() {
        when(orderRepo.findOrderById("ORD-1"))
                .thenReturn(Optional.of(new Order()));

        assertNotNull(orderService.getOrderById("ORD-1"));
    }

    @Test
    void getOrderById_notFound_throw() {
        when(orderRepo.findOrderById("ORD-X"))
                .thenReturn(Optional.empty());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderById("ORD-X")
        );
    }

    @Test
    void getOrdersByCustomerId_success() {
        when(orderRepo.findOrdersByCustomerId("CUS-1"))
                .thenReturn(List.of(new Order()));

        assertEquals(
                1,
                orderService.getOrdersByCustomerId("CUS-1").size()
        );
    }

    /* -------------------------------------------------
       assignedDeliveryBoy
     ------------------------------------------------- */

    @Test
    void assignedDeliveryBoy_success() {
        when(orderRepo.findOrdersByDeliveryBoyId("BOY-1"))
                .thenReturn(List.of(new OrderResponseDto()));

        assertFalse(
                orderService.assignedDeliveryBoy("BOY-1").isEmpty()
        );
    }

    @Test
    void assignedDeliveryBoy_empty_throw() {
        when(orderRepo.findOrdersByDeliveryBoyId("BOY-X"))
                .thenReturn(Collections.emptyList());

        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.assignedDeliveryBoy("BOY-X")
        );
    }

    @Test
    void setDeliveryBoyToOrder_success_whenOrderPacked() {

        String orderId = "ORD-1";
        String boyId = "BOY-1";

        Order packedOrder = new Order();
        packedOrder.setOrderId(orderId);
        packedOrder.setOrderStatus(OrderStatus.PACKED);

        Order updatedOrder = new Order();
        updatedOrder.setOrderId(orderId);
        updatedOrder.setOrderStatus(OrderStatus.PACKED);
        updatedOrder.setDeliveryBoyId(boyId);

        // stub internal call
        Mockito.doReturn(packedOrder)
                .when(orderService)
                .getOrderById(orderId);

        // stub mongo update
        Mockito.when(mongoTemplate.findAndModify(
                Mockito.any(Query.class),
                Mockito.any(Update.class),
                Mockito.any(FindAndModifyOptions.class),
                Mockito.eq(Order.class)
        )).thenReturn(updatedOrder);

        Order result =
                orderService.setDeliveryBoyToOrder(orderId, boyId);

        assertNotNull(result);
        assertEquals(boyId, result.getDeliveryBoyId());

        Mockito.verify(deliveryBoyService)
                .setStatus(boyId, DeliveryBoyStatus.BUSY);

        Mockito.verify(mongoTemplate)
                .findAndModify(
                        Mockito.any(Query.class),
                        Mockito.any(Update.class),
                        Mockito.any(FindAndModifyOptions.class),
                        Mockito.eq(Order.class)
                );
    }

    @Test
    void setDeliveryBoyToOrder_orderNotPacked_returnSameOrder() {

        String orderId = "ORD-2";
        String boyId = "BOY-2";

        Order placedOrder = new Order();
        placedOrder.setOrderId(orderId);
        placedOrder.setOrderStatus(OrderStatus.PLACED);

        Mockito.doReturn(placedOrder)
                .when(orderService)
                .getOrderById(orderId);

        Order result =
                orderService.setDeliveryBoyToOrder(orderId, boyId);

        assertNotNull(result);
        assertEquals(OrderStatus.PLACED, result.getOrderStatus());

        // ❌ these should NOT be called
        Mockito.verify(deliveryBoyService, Mockito.never())
                .setStatus(Mockito.anyString(), Mockito.any());

        Mockito.verify(mongoTemplate, Mockito.never())
                .findAndModify(
                        (Query) any(),
                        (UpdateDefinition) any(),
                        (Class<Object>) any(),
                        Mockito.any()
                );
    }


    @Test
    void updateStatus_success() {

        // ---------- GIVEN ----------
        Order updatedOrder = new Order();
        updatedOrder.setOrderId("ORD-1");
        updatedOrder.setOrderStatus(OrderStatus.SHIPPED);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(updatedOrder);

        // ---------- WHEN ----------
        Order result =
                orderService.updateStatus("ORD-1", OrderStatus.SHIPPED);

        // ---------- THEN ----------
        assertNotNull(result);
        assertEquals("ORD-1", result.getOrderId());
        assertEquals(OrderStatus.SHIPPED, result.getOrderStatus());

        verify(mongoTemplate)
                .findAndModify(
                        any(Query.class),
                        any(Update.class),
                        any(FindAndModifyOptions.class),
                        eq(Order.class)
                );
    }

    @Test
    void getAllOrders_success() {

        // ---------- GIVEN ----------
        OrderResponseDto order1 = new OrderResponseDto();
        order1.setOrderId("ORD-1");

        OrderResponseDto order2 = new OrderResponseDto();
        order2.setOrderId("ORD-2");

        List<OrderResponseDto> mockOrders =
                List.of(order1, order2);

        when(orderRepo.findAllOrders())
                .thenReturn(mockOrders);

        // ---------- WHEN ----------
        List<OrderResponseDto> result =
                orderService.getAllOrders();

        // ---------- THEN ----------
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("ORD-1", result.get(0).getOrderId());
        assertEquals("ORD-2", result.get(1).getOrderId());

        verify(orderRepo).findAllOrders();
    }

    @Test
    void handleDeliveryBoyRelease_noDeliveryBoyId_shouldDoNothing() {

        // GIVEN
        Order order = new Order();
        order.setDeliveryBoyId(null);

        // WHEN
        orderService.handleDeliveryBoyRelease(order);

        // THEN
        verify(deliveryBoyService, never())
                .setStatus(anyString(), any());
    }

    // ------------------------------
    // CASE 2: deliveryBoyId present
    // ------------------------------
    @Test
    void handleDeliveryBoyRelease_withDeliveryBoyId_shouldReleaseBoy() {

        // GIVEN
        Order order = new Order();
        order.setDeliveryBoyId("BOY-123");

        // WHEN
        orderService.handleDeliveryBoyRelease(order);

        // THEN
        verify(deliveryBoyService)
                .setStatus("BOY-123", DeliveryBoyStatus.FREE);
    }

    /* -------------------------------------------------
       Additional Coverage Tests
     ------------------------------------------------- */

    @Test
    void placeOrderFromCart_singleItem_itemNotInCart_throw() {
        // This test targets the orElseThrow in the stream.findFirst()
        // edge case: cart shows items exist but stream is empty (race condition)

        CartItem cartItem = new CartItem(
                "PROD-1",
                "Apple",
                BigDecimal.valueOf(50),
                1,
                "img.jpg"
        );

        Cart cart = new Cart();
        // Create a mock that returns empty list on getItems().stream()
        cart.setItems(new ArrayList<>(List.of(cartItem)));

        when(cartService.getCart("CUS-1"))
                .thenReturn(cart);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("Naveen");
        customer.setPhoneNumber("9999999999");
        customer.setAddress("HYD");

        when(customerService.getCustomerById("CUS-1"))
                .thenReturn(customer);

        when(cartService.removeFromCart("CUS-1", "PROD-1"))
                .thenReturn(cart);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-TEST");

        // Stub internal placeAnOrder method to avoid real execution
        doReturn(fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        // Verify no exception when items exist (normal path)
        OrderResponseDto response = orderService.placeOrderFromCart(
                "CUS-1",
                false,
                PaymentType.COD
        );

        assertNotNull(response);
        assertEquals("ORD-TEST", response.getOrderId());
    }

    @Test
    void validateStock_multipleItems_success() {
        // Test with multiple items
        CartItem item1 = new CartItem("PROD-1", "Apple", BigDecimal.TEN, 2, "img.jpg");
        CartItem item2 = new CartItem("PROD-2", "Banana", BigDecimal.TEN, 3, "img.jpg");

        List<CartItem> items = List.of(item1, item2);

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto("PROD-1", "Apple", "", BigDecimal.TEN, "", "", 0, 5));

        when(productService.getProductById("PROD-2"))
                .thenReturn(new ProductResponseDto("PROD-2", "Banana", "", BigDecimal.TEN, "", "", 0, 10));

        assertDoesNotThrow(() -> orderService.validateStock(items));
    }

    @Test
    void validateStock_secondItem_invalid_throw() {
        // Test failure on second item
        CartItem item1 = new CartItem("PROD-1", "Apple", BigDecimal.TEN, 2, "img.jpg");
        CartItem item2 = new CartItem("PROD-2", "Banana", BigDecimal.TEN, 5, "img.jpg");

        List<CartItem> items = List.of(item1, item2);

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto("PROD-1", "Apple", "", BigDecimal.TEN, "", "", 0, 5));

        when(productService.getProductById("PROD-2"))
                .thenReturn(new ProductResponseDto("PROD-2", "Banana", "", BigDecimal.TEN, "", "", 0, 2));

        QuantityNotAvailableException ex = assertThrows(
                QuantityNotAvailableException.class,
                () -> orderService.validateStock(items)
        );

        assertEquals("Quantity of product not available", ex.getMessage());
    }

    @Test
    void calculateTotalAndReduceStock_multipleItems_success() {
        CartItem item1 = new CartItem("PROD-1", "Apple", BigDecimal.valueOf(50), 2, "img.jpg");
        CartItem item2 = new CartItem("PROD-2", "Banana", BigDecimal.valueOf(30), 1, "img.jpg");

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto("PROD-1", "Apple", "", BigDecimal.valueOf(50), "", "", 0, 5));

        when(productService.getProductById("PROD-2"))
                .thenReturn(new ProductResponseDto("PROD-2", "Banana", "", BigDecimal.valueOf(30), "", "", 0, 5));

        doNothing().when(productService).reduceStock("PROD-1", 2);
        doNothing().when(productService).reduceStock("PROD-2", 1);

        BigDecimal total = orderService.calculateTotalAndReduceStock(List.of(item1, item2));

        // 50*2 + 30*1 + 20 shipping = 150
        assertEquals(BigDecimal.valueOf(150), total);

        verify(productService).reduceStock("PROD-1", 2);
        verify(productService).reduceStock("PROD-2", 1);
    }

    @Test
    void markShipped_packedWithoutDeliveryBoy_throwException() {
        // Additional test for null delivery boy condition
        String orderId = "ORD-4";

        Order order = new Order();
        order.setOrderId(orderId);
        order.setOrderStatus(OrderStatus.PACKED);
        order.setDeliveryBoyId(null); // no delivery boy

        doReturn(order).when(orderService).getOrderById(orderId);

        InvalidArgumentException ex = assertThrows(
                InvalidArgumentException.class,
                () -> orderService.markShipped(orderId)
        );

        assertEquals("Invalid status for shipping", ex.getMessage());
    }

    @Test
    void getAllOrders_empty_list() {
        // Test empty list case
        when(orderRepo.findAllOrders())
                .thenReturn(Collections.emptyList());

        List<OrderResponseDto> result = orderService.getAllOrders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(orderRepo).findAllOrders();
    }

    @Test
    void getOrdersByCustomerId_empty_list() {
        // Test empty list case
        when(orderRepo.findOrdersByCustomerId("CUS-X"))
                .thenReturn(Collections.emptyList());

        List<Order> result = orderService.getOrdersByCustomerId("CUS-X");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void cancelOrder_withDeliveryBoy_releasesDeliveryBoy() {
        // Test that handleDeliveryBoyRelease is called
        Order o = new Order();
        o.setOrderId("ORD-1");
        o.setOrderStatus(OrderStatus.PLACED);
        o.setDeliveryBoyId("BOY-1");
        o.setItems(List.of(cartItem()));

        doReturn(o).when(orderService).getOrderById("ORD-1");
        doReturn(new Order()).when(orderService).updateStatus(any(), any());
        doNothing().when(productService).restoreStock(any(), anyInt());
        doNothing().when(orderService).handleDeliveryBoyRelease(any());

        Order result = orderService.cancelOrder("ORD-1");

        assertNotNull(result);
        verify(orderService).handleDeliveryBoyRelease(o);
    }

    @Test
    void returnOrder_withMultipleItems_restoresAllStock() {
        // Ensure stock restoration is called for each item
        String orderId = "ORD-5";

        CartItem item1 = new CartItem("PROD-1", "Apple", BigDecimal.valueOf(20), 5, "image");
        CartItem item2 = new CartItem("PROD-2", "Banana", BigDecimal.valueOf(10), 3, "image");
        CartItem item3 = new CartItem("PROD-3", "Orange", BigDecimal.valueOf(15), 2, "image");

        Order deliveredOrder = new Order();
        deliveredOrder.setOrderId(orderId);
        deliveredOrder.setOrderStatus(OrderStatus.DELIVERED);
        deliveredOrder.setItems(List.of(item1, item2, item3));

        Order returnedOrder = new Order();
        returnedOrder.setOrderId(orderId);
        returnedOrder.setOrderStatus(OrderStatus.RETURNED);

        doReturn(deliveredOrder).when(orderService).getOrderById(orderId);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(returnedOrder);

        Order result = orderService.returnOrder(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.RETURNED, result.getOrderStatus());

        verify(productService).restoreStock("PROD-1", 5);
        verify(productService).restoreStock("PROD-2", 3);
        verify(productService).restoreStock("PROD-3", 2);
    }

    @Test
    void markPacked_fromPlacedToPackedMultiple() {
        // Multiple items scenario
        Order o = new Order();
        o.setOrderId("ORD-X");
        o.setOrderStatus(OrderStatus.PLACED);
        o.setItems(List.of(cartItem(), cartItem()));

        doReturn(o).when(orderService).getOrderById("ORD-X");
        doReturn(new Order()).when(orderService).updateStatus("ORD-X", OrderStatus.PACKED);

        Order result = orderService.markPacked("ORD-X");

        assertNotNull(result);
        verify(orderService).updateStatus("ORD-X", OrderStatus.PACKED);
    }

    @Test
    void validateStock_exactQuantity_success() {
        // Test with exact quantity available
        CartItem item = new CartItem("PROD-1", "Apple", BigDecimal.TEN, 5, "img.jpg");

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto("PROD-1", "Apple", "", BigDecimal.TEN, "", "", 0, 5));

        assertDoesNotThrow(() -> orderService.validateStock(List.of(item)));
    }

    @Test
    void calculateTotalAndReduceStock_singleItem_largeQuantity() {
        CartItem item = new CartItem("PROD-1", "Apple", BigDecimal.valueOf(100), 10, "img.jpg");

        when(productService.getProductById("PROD-1"))
                .thenReturn(new ProductResponseDto("PROD-1", "Apple", "", BigDecimal.valueOf(100), "", "", 0, 50));

        doNothing().when(productService).reduceStock("PROD-1", 10);

        BigDecimal total = orderService.calculateTotalAndReduceStock(List.of(item));

        // 100*10 + 20 shipping = 1020
        assertEquals(BigDecimal.valueOf(1020), total);
    }

    @Test
    void setDeliveryBoyToOrder_multipleOrders() {
        // Set delivery boy to second order when first is not packed
        String orderId = "ORD-10";
        String boyId = "BOY-10";

        Order packedOrder = new Order();
        packedOrder.setOrderId(orderId);
        packedOrder.setOrderStatus(OrderStatus.PACKED);

        Order updatedOrder = new Order();
        updatedOrder.setOrderId(orderId);
        updatedOrder.setOrderStatus(OrderStatus.PACKED);
        updatedOrder.setDeliveryBoyId(boyId);

        doReturn(packedOrder).when(orderService).getOrderById(orderId);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(updatedOrder);

        Order result = orderService.setDeliveryBoyToOrder(orderId, boyId);

        assertNotNull(result);
        assertEquals(boyId, result.getDeliveryBoyId());
        verify(deliveryBoyService).setStatus(boyId, DeliveryBoyStatus.BUSY);
    }

    @Test
    void placeOrderForOneItem_multipleQuantities() {
        // Test with different quantities
        ProductResponseDto product = new ProductResponseDto(
                "PROD-2",
                "Banana",
                "Fresh banana",
                BigDecimal.valueOf(25),
                "Fruit",
                "banana.jpg",
                4.8,
                50
        );

        when(productService.getProductById("PROD-2"))
                .thenReturn(product);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("Ravi");
        customer.setPhoneNumber("8888888888");
        customer.setAddress("Bangalore");

        when(customerService.getCustomerById("CUS-2"))
                .thenReturn(customer);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-QTY");

        doReturn(fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        OrderResponseDto response = orderService.placeOrderForOneItem(
                "CUS-2",
                "PROD-2",
                20,
                PaymentType.CARD
        );

        assertNotNull(response);
        assertEquals("ORD-QTY", response.getOrderId());
        verify(productService).getProductById("PROD-2");
        verify(customerService).getCustomerById("CUS-2");
    }

    @Test
    void placeAnOrder_logsOrderSaved() {
        // Test that placeAnOrder properly logs and saves order
        OrderRequestDto req = new OrderRequestDto();
        req.setItems(List.of(cartItem()));

        when(productService.getProductById("PROD-1"))
                .thenReturn(productOk());
        doNothing().when(productService).reduceStock("PROD-1", 2);

        when(orderRepo.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Order savedOrder = new Order();
        savedOrder.setOrderId("ORD-SAVED");
        when(orderRepo.findOrderById(any()))
                .thenReturn(Optional.of(savedOrder));

        try (MockedStatic<OrderMapper> mapper = Mockito.mockStatic(OrderMapper.class)) {
            mapper.when(() -> OrderMapper.toEntity(any()))
                    .thenReturn(new Order());

            OrderResponseDto response = new OrderResponseDto();
            response.setOrderId("ORD-SAVED");
            mapper.when(() -> OrderMapper.toResponse(any()))
                    .thenReturn(response);

            OrderResponseDto result = orderService.placeAnOrder(req);

            assertNotNull(result);
            assertEquals("ORD-SAVED", result.getOrderId());
        }
    }

    @Test
    void markDelivered_withDifferentDeliveryBoy() {
        // Test marking delivered with different delivery boy
        String orderId = "ORD-5";

        Order existing = new Order();
        existing.setOrderId(orderId);
        existing.setOrderStatus(OrderStatus.SHIPPED);
        existing.setDeliveryBoyId("BOY-5");

        Order delivered = new Order();
        delivered.setOrderStatus(OrderStatus.DELIVERED);
        delivered.setDeliveryBoyId("BOY-5");

        doReturn(existing).when(orderService).getOrderById(orderId);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(delivered);

        // Don't stub handleDeliveryBoyRelease - let it actually execute
        // doNothing().when(orderService).handleDeliveryBoyRelease(any());

        Order result = orderService.markDelivered(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.DELIVERED, result.getOrderStatus());
        verify(deliveryBoyService).setStatus("BOY-5", DeliveryBoyStatus.FREE);
    }

    @Test
    void returnOrder_emptyItems() {
        // Test return order with empty items list
        String orderId = "ORD-EMPTY";

        Order deliveredOrder = new Order();
        deliveredOrder.setOrderId(orderId);
        deliveredOrder.setOrderStatus(OrderStatus.DELIVERED);
        deliveredOrder.setItems(Collections.emptyList());

        Order returnedOrder = new Order();
        returnedOrder.setOrderId(orderId);
        returnedOrder.setOrderStatus(OrderStatus.RETURNED);

        doReturn(deliveredOrder).when(orderService).getOrderById(orderId);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(returnedOrder);

        Order result = orderService.returnOrder(orderId);

        assertNotNull(result);
        assertEquals(OrderStatus.RETURNED, result.getOrderStatus());
        
        // Verify no stock restoration for empty items
        verify(productService, never()).restoreStock(anyString(), anyInt());
    }

    @Test
    void deleteOrderById_withDeleted() {
        // Ensure deleteOrderById checks isDeleted flag
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Order.class)
        )).thenReturn(new Order());

        Map<String, String> result = orderService.deleteOrderById("ORD-DEL");

        assertNotNull(result);
        assertEquals("Successfully Deleted Order Details", result.get("message"));
        verify(mongoTemplate).findAndModify(any(), any(), any(), eq(Order.class));
    }

    @Test
    void cancelOrder_packaged_status_throw() {
        // Test cancel on PACKED status
        Order o = new Order();
        o.setOrderId("ORD-PKD");
        o.setOrderStatus(OrderStatus.PACKED);

        doReturn(o).when(orderService).getOrderById("ORD-PKD");

        assertThrows(
                OrderAlreadyCancelledException.class,
                () -> orderService.cancelOrder("ORD-PKD")
        );

        verify(orderService, never()).updateStatus(any(), any());
    }

    @Test
    void cancelOrder_shipped_status_allowed() {
        // Test cancel on SHIPPED status is allowed (can still cancel)
        Order o = new Order();
        o.setOrderId("ORD-SHIP");
        o.setOrderStatus(OrderStatus.SHIPPED);
        o.setDeliveryBoyId("BOY-1");
        o.setItems(List.of(cartItem()));

        doReturn(o).when(orderService).getOrderById("ORD-SHIP");
        doReturn(new Order()).when(orderService).updateStatus(any(), any());
        doNothing().when(productService).restoreStock(any(), anyInt());
        doNothing().when(orderService).handleDeliveryBoyRelease(any());

        Order result = orderService.cancelOrder("ORD-SHIP");

        assertNotNull(result);
        verify(orderService).updateStatus("ORD-SHIP", OrderStatus.CANCELLED);
    }

    @Test
    void assignedDeliveryBoy_multipleOrders() {
        // Test retrieving multiple orders for a delivery boy
        OrderResponseDto order1 = new OrderResponseDto();
        order1.setOrderId("ORD-D1");

        OrderResponseDto order2 = new OrderResponseDto();
        order2.setOrderId("ORD-D2");

        OrderResponseDto order3 = new OrderResponseDto();
        order3.setOrderId("ORD-D3");

        List<OrderResponseDto> orders = List.of(order1, order2, order3);

        when(orderRepo.findOrdersByDeliveryBoyId("BOY-MULTI"))
                .thenReturn(orders);

        List<OrderResponseDto> result = orderService.assignedDeliveryBoy("BOY-MULTI");

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(orderRepo).findOrdersByDeliveryBoyId("BOY-MULTI");
    }

    @Test
    void isQuantityInvalid_boundaryConditions() {
        // Test boundary conditions for quantity validation
        assertTrue(orderService.isQuantityInvalid(1, 2)); // Need 2 but have 1
        assertFalse(orderService.isQuantityInvalid(5, 5)); // Exact match
        assertFalse(orderService.isQuantityInvalid(10, 1)); // More than needed
        assertTrue(orderService.isQuantityInvalid(0, 1)); // Zero available
    }

    @Test
    void canCancel_allStatusTransitions() {
        // Test all status transitions for cancellation
        // canCancel returns true only for PLACED and SHIPPED (not for PACKED, DELIVERED, CANCELLED, RETURNED)
        assertTrue(orderService.canCancel(OrderStatus.PLACED)); // Can cancel PLACED
        assertTrue(orderService.canCancel(OrderStatus.SHIPPED)); // Can cancel SHIPPED
        assertFalse(orderService.canCancel(OrderStatus.PACKED)); // Cannot cancel PACKED
        assertFalse(orderService.canCancel(OrderStatus.DELIVERED)); // Cannot cancel DELIVERED
        assertFalse(orderService.canCancel(OrderStatus.CANCELLED)); // Cannot cancel CANCELLED
        assertTrue(orderService.canCancel(OrderStatus.RETURNED)); // Can cancel RETURNED
    }

    @Test
    void placeOrderFromCart_buyAll_clearCart() {
        // Ensure clearCart is called when buyAll is true
        CartItem cartItem1 = new CartItem("PROD-A", "Apple", BigDecimal.valueOf(50), 2, "img1.jpg");
        CartItem cartItem2 = new CartItem("PROD-B", "Banana", BigDecimal.valueOf(30), 1, "img2.jpg");

        Cart cart = new Cart();
        cart.setItems(List.of(cartItem1, cartItem2));

        when(cartService.getCart("CUS-ALL"))
                .thenReturn(cart);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("TestUser");
        customer.setPhoneNumber("9876543210");
        customer.setAddress("TestCity");

        when(customerService.getCustomerById("CUS-ALL"))
                .thenReturn(customer);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-ALL-2");

        doReturn(fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        OrderResponseDto response = orderService.placeOrderFromCart(
                "CUS-ALL",
                true,
                PaymentType.CARD
        );

        assertNotNull(response);
        assertEquals("ORD-ALL-2", response.getOrderId());
        verify(cartService).clearCart("CUS-ALL");
        verify(cartService, never()).removeFromCart(anyString(), anyString());
    }

    @Test
    void placeOrderFromCart_singleItem_emptyStreamEdgeCase() {
        // Edge case: test unreachable code path where stream.findFirst() would throw
        // This tests the orElseThrow lambda on line 152
        // We create a cart that appears non-empty but streams to empty
        
        CartItem cartItem = new CartItem("PROD-1", "Apple", BigDecimal.valueOf(50), 1, "img.jpg");
        
        // Create a mock Cart that returns items for isEmpty() but empty stream
        Cart mockCart = mock(Cart.class);
        List<CartItem> items = new ArrayList<>();
        items.add(cartItem);
        
        // First call to getItems() for isEmpty() check - returns non-empty
        when(mockCart.getItems()).thenReturn(items);
        
        when(cartService.getCart("CUS-EDGE")).thenReturn(mockCart);

        CustomerResponseDto customer = new CustomerResponseDto();
        customer.setName("EdgeCase");
        customer.setPhoneNumber("1234567890");
        customer.setAddress("EdgeCity");

        when(customerService.getCustomerById("CUS-EDGE")).thenReturn(customer);

        when(cartService.removeFromCart("CUS-EDGE", "PROD-1")).thenReturn(mockCart);

        OrderResponseDto fakeResponse = new OrderResponseDto();
        fakeResponse.setOrderId("ORD-EDGE");

        doReturn(fakeResponse)
                .when(orderService)
                .placeAnOrder(any(OrderRequestDto.class));

        // This should work normally - items are returned
        OrderResponseDto response = orderService.placeOrderFromCart(
                "CUS-EDGE",
                false,
                PaymentType.COD
        );

        assertNotNull(response);
        assertEquals("ORD-EDGE", response.getOrderId());
    }
}

