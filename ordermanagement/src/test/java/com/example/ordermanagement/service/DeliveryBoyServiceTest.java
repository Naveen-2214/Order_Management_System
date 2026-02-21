package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyRequestDto;
import com.example.ordermanagement.dto.deliveryboydto.DeliveryBoyResponseDto;
import com.example.ordermanagement.exceptionhandler.AgentNotFoundException;
import com.example.ordermanagement.exceptionhandler.CustomerNotFoundException;
import com.example.ordermanagement.exceptionhandler.DeliveryBoyNotFoundException;
import com.example.ordermanagement.exceptionhandler.InvalidArgumentException;
import com.example.ordermanagement.mapper.DeliveryBoyMapper;
import com.example.ordermanagement.model.DeliveryBoy;
import com.example.ordermanagement.model.enums.DeliveryBoyStatus;
import com.example.ordermanagement.repository.DeliveryBoyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryBoyServiceTest {

    @Mock
    private DeliveryBoyRepository deliveryBoyRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DeliveryBoyService deliveryBoyService;

    private DeliveryBoyRequestDto requestDto;
    private DeliveryBoy deliveryBoy;
    private DeliveryBoyResponseDto responseDto;

    @BeforeEach
    void setup() {
        requestDto = new DeliveryBoyRequestDto(
                "Naveen",
                "naveen@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        deliveryBoy = new DeliveryBoy();
        deliveryBoy.setDeliveryBoyId("BOY-1");
        deliveryBoy.setPassword("pwd");
        deliveryBoy.setActive(true);

        responseDto = new DeliveryBoyResponseDto();
        responseDto.setDeliveryBoyId("BOY-1");
        responseDto.setEmail("naveen@gmail.com");
        responseDto.setActive(true);
    }

    // --------------------------------------------------
    // addDeliveryAgent
    // --------------------------------------------------

    @Test
    void addDeliveryAgent_noExistingAgents_success() {

        DeliveryBoyRequestDto requestDto = new DeliveryBoyRequestDto(
                "Naveen",
                "naveen@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        // getAllDeliveryAgents() → EMPTY
        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(Collections.emptyList());

        when(passwordEncoder.encode("pwd"))
                .thenReturn("ENC_PWD");

        DeliveryBoy entity = new DeliveryBoy();
        entity.setPassword("pwd");

        DeliveryBoyResponseDto responseDto = new DeliveryBoyResponseDto();

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toEntity(any()))
                    .thenReturn(entity);

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(responseDto);

            when(deliveryBoyRepository.save(any()))
                    .thenReturn(entity);

            DeliveryBoyResponseDto result =
                    deliveryBoyService.addDeliveryAgent(requestDto);

            assertNotNull(result);
            verify(passwordEncoder).encode("pwd");
            verify(deliveryBoyRepository).save(any());
        }
    }

    @Test
    void addDeliveryAgent_existingAgents_duplicateEmail_throwException() {

        DeliveryBoyRequestDto requestDto = new DeliveryBoyRequestDto(
                "Naveen",
                "dup@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setEmail("dup@gmail.com");

        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> deliveryBoyService.addDeliveryAgent(requestDto)
                );

        assertEquals("Email already exists", ex.getMessage());
        verify(deliveryBoyRepository, never()).save(any());
    }

    @Test
    void addDeliveryAgent_existingAgents_uniqueEmail_success() {

        DeliveryBoyRequestDto requestDto = new DeliveryBoyRequestDto(
                "Naveen",
                "new@gmail.com",
                "9999999999",
                "Hyd",
                "pwd"
        );

        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setEmail("old@gmail.com");

        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        when(passwordEncoder.encode("pwd"))
                .thenReturn("ENC_PWD");

        DeliveryBoy entity = new DeliveryBoy();
        entity.setPassword("pwd");

        DeliveryBoyResponseDto responseDto = new DeliveryBoyResponseDto();

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toEntity(any()))
                    .thenReturn(entity);

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(responseDto);

            when(deliveryBoyRepository.save(any()))
                    .thenReturn(entity);

            DeliveryBoyResponseDto result =
                    deliveryBoyService.addDeliveryAgent(requestDto);

            assertNotNull(result);
            verify(passwordEncoder).encode("pwd");
            verify(deliveryBoyRepository).save(any());
        }
    }

    @Test
    void getAllDeliveryAgents_success() {

        // Arrange
        DeliveryBoyResponseDto agent1 = new DeliveryBoyResponseDto();
        DeliveryBoyResponseDto agent2 = new DeliveryBoyResponseDto();

        List<DeliveryBoyResponseDto> mockList = List.of(agent1, agent2);

        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(mockList);

        // Act
        List<DeliveryBoyResponseDto> result =
                deliveryBoyService.getAllDeliveryAgents();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        verify(deliveryBoyRepository).findAllAgents();
    }

    @Test
    void getDeliveryBoyById_success() {

        // Arrange
        DeliveryBoyResponseDto dto = new DeliveryBoyResponseDto();
        dto.setDeliveryBoyId("BOY-1");

        when(deliveryBoyRepository.findDeliveryBoyById("BOY-1"))
                .thenReturn(dto);

        // Act
        DeliveryBoyResponseDto result =
                deliveryBoyService.getDeliveryBoyById("BOY-1");

        // Assert
        assertNotNull(result);
        assertEquals("BOY-1", result.getDeliveryBoyId());

        verify(deliveryBoyRepository)
                .findDeliveryBoyById("BOY-1");
    }

    @Test
    void getDeliveryBoyById_notFound_shouldThrowException() {

        // Arrange
        when(deliveryBoyRepository.findDeliveryBoyById("BOY-X"))
                .thenReturn(null);

        // Act + Assert
        CustomerNotFoundException ex =
                assertThrows(
                        CustomerNotFoundException.class,
                        () -> deliveryBoyService.getDeliveryBoyById("BOY-X")
                );

        assertEquals("Delivery Boy not found", ex.getMessage());

        verify(deliveryBoyRepository)
                .findDeliveryBoyById("BOY-X");
    }

    @Test
    void getDeliveryBoyByEmail_success() {

        // Arrange
        DeliveryBoyResponseDto dto = new DeliveryBoyResponseDto();
        dto.setEmail("naveen@gmail.com");

        when(deliveryBoyRepository.findDeliveryBoyByEmail("naveen@gmail.com"))
                .thenReturn(Optional.of(dto));

        // Act
        DeliveryBoyResponseDto result =
                deliveryBoyService.getDeliveryBoyByEmail("naveen@gmail.com");

        // Assert
        assertNotNull(result);
        assertEquals("naveen@gmail.com", result.getEmail());

        verify(deliveryBoyRepository)
                .findDeliveryBoyByEmail("naveen@gmail.com");
    }

    @Test
    void getDeliveryBoyByEmail_notFound_shouldThrowException() {

        // Arrange
        when(deliveryBoyRepository.findDeliveryBoyByEmail("missing@gmail.com"))
                .thenReturn(Optional.empty());

        // Act + Assert
        AgentNotFoundException ex =
                assertThrows(
                        AgentNotFoundException.class,
                        () -> deliveryBoyService.getDeliveryBoyByEmail("missing@gmail.com")
                );

        assertEquals("Agent Not Found", ex.getMessage());

        verify(deliveryBoyRepository)
                .findDeliveryBoyByEmail("missing@gmail.com");
    }

    @Test
    void getActiveDeliveryAgents_success() {

        // Arrange
        DeliveryBoyResponseDto agent = new DeliveryBoyResponseDto();
        agent.setDeliveryBoyId("BOY-1");

        List<DeliveryBoyResponseDto> agents = List.of(agent);

        when(deliveryBoyRepository.findActiveAgents())
                .thenReturn(agents);

        // Act
        List<DeliveryBoyResponseDto> result =
                deliveryBoyService.getActiveDeliveryAgents();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("BOY-1", result.get(0).getDeliveryBoyId());

        verify(deliveryBoyRepository).findActiveAgents();
    }

    @Test
    void getActiveDeliveryAgents_emptyList() {

        // Arrange
        when(deliveryBoyRepository.findActiveAgents())
                .thenReturn(Collections.emptyList());

        // Act
        List<DeliveryBoyResponseDto> result =
                deliveryBoyService.getActiveDeliveryAgents();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(deliveryBoyRepository).findActiveAgents();
    }

    @Test
    void changeDeliveryBoyDetails_success_withPassword() {

        // GIVEN
        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setDeliveryBoyId("BOY-1");
        existing.setEmail("old@gmail.com");

        // ✅ FIX: stub repository, NOT service
        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setName("Naveen");
        request.setEmail("new@gmail.com");
        request.setAddress("HYD");
        request.setPhoneNumber("9999");
        request.setPassword("pwd");

        when(passwordEncoder.encode("pwd"))
                .thenReturn("ENC");

        DeliveryBoy updatedEntity = new DeliveryBoy();
        updatedEntity.setDeliveryBoyId("BOY-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(updatedEntity);

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(new DeliveryBoyResponseDto());

            // WHEN
            DeliveryBoyResponseDto result =
                    deliveryBoyService.changeDeliveryBoyDetails("BOY-1", request);

            // THEN
            assertNotNull(result);
            verify(passwordEncoder).encode("pwd"); // 🔥 password branch covered
        }
    }

    @Test
    void changeDeliveryBoyDetails_success_withEmptyPassword() {

        // GIVEN
        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setDeliveryBoyId("BOY-1");
        existing.setEmail("old@gmail.com");

        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setName("Naveen");
        request.setEmail("new@gmail.com");
        request.setPassword(""); // Empty password - should NOT be encoded

        DeliveryBoy updatedEntity = new DeliveryBoy();
        updatedEntity.setDeliveryBoyId("BOY-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(updatedEntity);

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(new DeliveryBoyResponseDto());

            // WHEN
            DeliveryBoyResponseDto result =
                    deliveryBoyService.changeDeliveryBoyDetails("BOY-1", request);

            // THEN
            assertNotNull(result);
            verify(passwordEncoder, never()).encode(any()); // 🔥 empty password NOT encoded
        }
    }

    @Test
    void changeDeliveryBoyDetails_success_withoutPassword() {

        // GIVEN
        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setDeliveryBoyId("BOY-1");
        existing.setEmail("old@gmail.com");

        // ✅ FIX: stub repository, not service
        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setName("Naveen");
        request.setEmail("new@gmail.com");
        request.setPassword(null); // 🔥 branch coverage (NO password update)

        DeliveryBoy entity = new DeliveryBoy();
        entity.setDeliveryBoyId("BOY-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(entity);

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(new DeliveryBoyResponseDto());

            // WHEN
            DeliveryBoyResponseDto result =
                    deliveryBoyService.changeDeliveryBoyDetails("BOY-1", request);

            // THEN
            assertNotNull(result);

            // 🔥 CRITICAL ASSERTION: password NOT encoded
            verify(passwordEncoder, never()).encode(any());
        }
    }

    @Test
    void changeDeliveryBoyDetails_duplicateEmail_throw() {

        // GIVEN
        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setDeliveryBoyId("BOY-2");
        existing.setEmail("dup@gmail.com");

        // ✅ FIX: mock repository, NOT service
        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setEmail("dup@gmail.com");

        // WHEN + THEN
        InvalidArgumentException ex =
                assertThrows(
                        InvalidArgumentException.class,
                        () -> deliveryBoyService
                                .changeDeliveryBoyDetails("BOY-1", request)
                );

        assertEquals("Email already exists", ex.getMessage());

        // 🔥 ensure DB update never happens
        verify(mongoTemplate, never())
                .findAndModify(any(), any(), any(), eq(DeliveryBoy.class));
    }

    @Test
    void changeDeliveryBoyDetails_notFound_throw() {

        // GIVEN
        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setDeliveryBoyId("BOY-1");
        existing.setEmail("old@gmail.com");

        // ✅ FIX: mock repository, NOT service
        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setEmail("new@gmail.com");

        // 🔥 simulate "not found" from Mongo
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(null);

        // WHEN + THEN
        CustomerNotFoundException ex =
                assertThrows(
                        CustomerNotFoundException.class,
                        () -> deliveryBoyService
                                .changeDeliveryBoyDetails("BOY-X", request)
                );

        assertEquals("Delivery Boy not found", ex.getMessage());
    }



    @Test
    void changeDeliveryBoyToInActive_whenActive_shouldSetInactive() {

        DeliveryBoyResponseDto activeBoy = new DeliveryBoyResponseDto();
        activeBoy.setDeliveryBoyId("BOY-1");
        activeBoy.setActive(true);

        DeliveryBoyService spyService = spy(deliveryBoyService);

        // mock internal call
        doReturn(activeBoy)
                .when(spyService)
                .getDeliveryBoyById("BOY-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(new DeliveryBoy());

        Map<String, String> result =
                spyService.changeDeliveryBoyToActiveOrInActive("BOY-1");

        assertEquals(
                "Successfully Delivery Boy set to Inactive",
                result.get("message")
        );
    }

    // -------------------------------------------------
    // 2️⃣ INACTIVE → ACTIVE
    // -------------------------------------------------
    @Test
    void changeDeliveryBoyToInActive_whenInactive_shouldSetActive() {

        DeliveryBoyResponseDto inactiveBoy = new DeliveryBoyResponseDto();
        inactiveBoy.setDeliveryBoyId("BOY-2");
        inactiveBoy.setActive(false);

        DeliveryBoyService spyService = spy(deliveryBoyService);

        doReturn(inactiveBoy)
                .when(spyService)
                .getDeliveryBoyById("BOY-2");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(new DeliveryBoy());

        Map<String, String> result =
                spyService.changeDeliveryBoyToActiveOrInActive("BOY-2");

        assertEquals(
                "Successfully Delivery Boy set to Active",
                result.get("message")
        );
    }

    // -------------------------------------------------
    // 3️⃣ DELIVERY BOY NOT FOUND
    // -------------------------------------------------
    @Test
    void changeDeliveryBoyToInActive_notFound_shouldThrow() {

        DeliveryBoyService spyService = spy(deliveryBoyService);

        doThrow(new CustomerNotFoundException("Delivery Boy not found"))
                .when(spyService)
                .getDeliveryBoyById("BOY-X");

        assertThrows(
                CustomerNotFoundException.class,
                () -> spyService.changeDeliveryBoyToActiveOrInActive("BOY-X")
        );
    }

    @Test
    void setStatus_success() {

        DeliveryBoy updatedBoy = new DeliveryBoy();
        updatedBoy.setDeliveryBoyId("BOY-1");
        updatedBoy.setDeliveryBoyStatus(DeliveryBoyStatus.BUSY);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(updatedBoy);

        // should NOT throw
        assertDoesNotThrow(() ->
                deliveryBoyService.setStatus("BOY-1", DeliveryBoyStatus.BUSY)
        );

        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        );
    }
    @Test
    void setStatus_toFree_success() {

        DeliveryBoy updatedBoy = new DeliveryBoy();
        updatedBoy.setDeliveryBoyId("BOY-2");
        updatedBoy.setDeliveryBoyStatus(DeliveryBoyStatus.FREE);

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(updatedBoy);

        assertDoesNotThrow(() ->
                deliveryBoyService.setStatus("BOY-2", DeliveryBoyStatus.FREE)
        );

        verify(mongoTemplate).findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        );
    }

    // --------------------------------------------------
    // 2️⃣ DELIVERY BOY NOT FOUND
    // --------------------------------------------------
    @Test
    void setStatus_deliveryBoyNotFound_shouldThrow() {

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(null);

        DeliveryBoyNotFoundException ex =
                assertThrows(
                        DeliveryBoyNotFoundException.class,
                        () -> deliveryBoyService.setStatus(
                                "BOY-X",
                                DeliveryBoyStatus.FREE
                        )
                );

        assertEquals("Delivery Boy not found", ex.getMessage());
    }

    @Test
    void changeDeliveryBoyDetails_sameEmail_success() {

        // GIVEN - When updating own email (no conflict)
        DeliveryBoyResponseDto existing = new DeliveryBoyResponseDto();
        existing.setDeliveryBoyId("BOY-1");
        existing.setEmail("same@gmail.com");

        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(existing));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setName("Naveen Updated");
        request.setEmail("same@gmail.com"); // Same email
        request.setPassword("newpwd");

        when(passwordEncoder.encode("newpwd"))
                .thenReturn("ENC_NEW");

        DeliveryBoy updatedEntity = new DeliveryBoy();
        updatedEntity.setDeliveryBoyId("BOY-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(updatedEntity);

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(new DeliveryBoyResponseDto());

            // WHEN
            DeliveryBoyResponseDto result =
                    deliveryBoyService.changeDeliveryBoyDetails("BOY-1", request);

            // THEN - should succeed (same id, same email)
            assertNotNull(result);
            verify(passwordEncoder).encode("newpwd");
        }
    }

    @Test
    void changeDeliveryBoyDetails_multipleExistingAgents_noDuplicate_success() {

        // GIVEN - Multiple agents, but no email conflict
        DeliveryBoyResponseDto agent1 = new DeliveryBoyResponseDto();
        agent1.setDeliveryBoyId("BOY-1");
        agent1.setEmail("agent1@gmail.com");

        DeliveryBoyResponseDto agent2 = new DeliveryBoyResponseDto();
        agent2.setDeliveryBoyId("BOY-2");
        agent2.setEmail("agent2@gmail.com");

        when(deliveryBoyRepository.findAllAgents())
                .thenReturn(List.of(agent1, agent2));

        DeliveryBoyRequestDto request = new DeliveryBoyRequestDto();
        request.setName("Updated");
        request.setEmail("new@gmail.com"); // New email, no conflict
        request.setPassword("pwd");

        when(passwordEncoder.encode("pwd"))
                .thenReturn("ENC");

        DeliveryBoy updatedEntity = new DeliveryBoy();
        updatedEntity.setDeliveryBoyId("BOY-1");

        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(DeliveryBoy.class)
        )).thenReturn(updatedEntity);

        try (MockedStatic<DeliveryBoyMapper> mapper =
                     Mockito.mockStatic(DeliveryBoyMapper.class)) {

            mapper.when(() -> DeliveryBoyMapper.toResponse(any()))
                    .thenReturn(new DeliveryBoyResponseDto());

            // WHEN
            DeliveryBoyResponseDto result =
                    deliveryBoyService.changeDeliveryBoyDetails("BOY-1", request);

            // THEN
            assertNotNull(result);
        }
    }

}
