package com.akhterhunt.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.client.RestClientException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import com.akhterhunt.dto.BookingDTO;
import com.akhterhunt.dto.RouteDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.Role;
import com.akhterhunt.enums.VehicleType;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.FareService;
import com.akhterhunt.service.MapService;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FareService fareService;

    @Mock
    private MapService mapService;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private User customer;
    private BookingDTO bookingDTO;
    private Booking booking;

    private static final String EMAIL =
            "customer@example.com";


    /* =====================================
       TEST DATA SETUP
    ===================================== */

    @BeforeEach
    void setUp() {

        customer = new User();

        customer.setId(1L);
        customer.setName("Test Customer");
        customer.setEmail(EMAIL);
        customer.setRole(Role.CUSTOMER);
        customer.setEnabled(true);


        bookingDTO = new BookingDTO();

        bookingDTO.setPickupLocation("Patna Junction");
        bookingDTO.setDropLocation("Patna Airport");

        bookingDTO.setVehicleType(VehicleType.MINI);

        bookingDTO.setPickupLat(25.6022);
        bookingDTO.setPickupLng(85.1370);

        bookingDTO.setDropLat(25.5913);
        bookingDTO.setDropLng(85.0880);

        bookingDTO.setDistance(10.0);


        booking = new Booking();

        booking.setId(101L);
        booking.setCustomer(customer);
        booking.setStatus(BookingStatus.PENDING);

        booking.setPickupLocation("Patna Junction");
        booking.setDropLocation("Patna Airport");

        booking.setVehicleType(VehicleType.MINI);
        booking.setDistance(10.0);
        booking.setFare(new BigDecimal("160.00"));
    }


    /* =====================================
       HELPER METHOD
    ===================================== */

    private void mockCustomer() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(customer));
    }


    /* =====================================
       TEST 1: SUCCESSFUL BOOKING
    ===================================== */

    @Test
    void testCreateBookingSuccess() {

        mockCustomer();

        RouteDTO route = new RouteDTO(
                10.0,
                25.0,
                "test-geometry"
        );

        when(mapService.calculateRoute(
                anyDouble(),
                anyDouble(),
                anyDouble(),
                anyDouble()))
                .thenReturn(route);

        when(fareService.calculateFare(
                VehicleType.MINI, 10.0))
                .thenReturn(new BigDecimal("160.00"));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> {

                    Booking savedBooking =
                            invocation.getArgument(0);

                    savedBooking.setId(101L);

                    return savedBooking;
                });


        Booking result = bookingService.createBooking(
                bookingDTO, EMAIL);


        assertNotNull(result);

        assertEquals(101L, result.getId());

        assertEquals(
                BookingStatus.PENDING,
                result.getStatus());

        assertEquals(
                new BigDecimal("160.00"),
                result.getFare());

        assertEquals(
                "Patna Junction",
                result.getPickupLocation());

        assertEquals(
                "Patna Airport",
                result.getDropLocation());

        assertEquals(
                VehicleType.MINI,
                result.getVehicleType());

        assertEquals(
                10.0,
                result.getDistance(), 0.001);

        assertEquals(
                25.0,
                result.getEstimatedDuration(), 0.001);

        assertEquals(customer, result.getCustomer());


        verify(bookingRepository, times(1))
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 2: CUSTOMER NOT FOUND
    ===================================== */

    @Test
    void testCustomerNotFound() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 3: DISABLED CUSTOMER
    ===================================== */

    @Test
    void testDisabledCustomer() {

        customer.setEnabled(false);

        mockCustomer();

        assertThrows(
                UnauthorizedActionException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 4: INVALID USER ROLE
    ===================================== */

    @Test
    void testInvalidUserRole() {

        customer.setRole(Role.DRIVER);

        mockCustomer();

        assertThrows(
                UnauthorizedActionException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 5: NULL BOOKING DTO
    ===================================== */

    @Test
    void testNullBookingDTO() {

        mockCustomer();

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        null, EMAIL));

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 6: INVALID PICKUP LOCATION
    ===================================== */

    @Test
    void testInvalidPickupLocation() {

        mockCustomer();

        bookingDTO.setPickupLocation("");

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);
    }


    /* =====================================
       TEST 7: INVALID DROP LOCATION
    ===================================== */

    @Test
    void testInvalidDropLocation() {

        mockCustomer();

        bookingDTO.setDropLocation("");

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);
    }


    /* =====================================
       TEST 8: SAME PICKUP AND DROP
    ===================================== */

    @Test
    void testSamePickupAndDrop() {

        mockCustomer();

        bookingDTO.setDropLocation(
                bookingDTO.getPickupLocation());

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);
    }


    /* =====================================
       TEST 9: INVALID VEHICLE TYPE
    ===================================== */

    @Test
    void testInvalidVehicleType() {

        mockCustomer();

        bookingDTO.setVehicleType(null);

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);
    }


    /* =====================================
       TEST 10: MISSING COORDINATES
    ===================================== */

    @Test
    void testMissingCoordinates() {

        mockCustomer();

        bookingDTO.setPickupLat(null);

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);
    }


    /* =====================================
       TEST 11: INVALID COORDINATES
    ===================================== */

    @Test
    void testInvalidCoordinates() {

        mockCustomer();

        bookingDTO.setPickupLat(100.0);

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(mapService, fareService);
    }


    /* =====================================
       TEST 12: MAP SERVICE FAILURE
    ===================================== */

    @Test
    void testMapServiceFailure() {

        mockCustomer();

        when(mapService.calculateRoute(
                anyDouble(),
                anyDouble(),
                anyDouble(),
                anyDouble()))
                .thenThrow(
                    new RestClientException(
                            "Map API unavailable"));

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(fareService);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 13: NULL ROUTE RESPONSE
    ===================================== */

    @Test
    void testNullRouteResponse() {

        mockCustomer();

        when(mapService.calculateRoute(
                anyDouble(),
                anyDouble(),
                anyDouble(),
                anyDouble()))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(fareService);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 14: INVALID ROUTE DISTANCE
    ===================================== */

    @Test
    void testInvalidRouteDistance() {

        mockCustomer();

        RouteDTO route = new RouteDTO(
                0.0, 25.0, "test-geometry");

        when(mapService.calculateRoute(
                anyDouble(),
                anyDouble(),
                anyDouble(),
                anyDouble()))
                .thenReturn(route);

        assertThrows(
                BadRequestException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(fareService);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 15: INVALID ROUTE DURATION
    ===================================== */

    @Test
    void testInvalidRouteDuration() {

        mockCustomer();

        RouteDTO route = new RouteDTO(
                10.0, -5.0, "test-geometry");

        when(mapService.calculateRoute(
                anyDouble(),
                anyDouble(),
                anyDouble(),
                anyDouble()))
                .thenReturn(route);

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        bookingDTO, EMAIL));

        verifyNoInteractions(fareService);

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 16: SERVER-SIDE FARE CALCULATION
    ===================================== */

    @Test
    void testServerSideFareCalculation() {

        mockCustomer();

        // Incorrect distance received from frontend
        bookingDTO.setDistance(1.0);

        // Actual distance calculated by server
        RouteDTO route = new RouteDTO(
                20.0, 40.0, "test-geometry");

        when(mapService.calculateRoute(
                anyDouble(),
                anyDouble(),
                anyDouble(),
                anyDouble()))
                .thenReturn(route);

        when(fareService.calculateFare(
                VehicleType.MINI, 20.0))
                .thenReturn(new BigDecimal("280.00"));

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));


        Booking result = bookingService.createBooking(
                bookingDTO, EMAIL);


        assertEquals(
                20.0,
                result.getDistance(), 0.001);

        assertEquals(
                new BigDecimal("280.00"),
                result.getFare());

        verify(fareService)
                .calculateFare(VehicleType.MINI, 20.0);

        verify(fareService, never())
                .calculateFare(VehicleType.MINI, 1.0);
    }


    /* =====================================
       TEST 17: CUSTOMER BOOKING HISTORY
    ===================================== */

    @Test
    void testGetCustomerBookings() {

        mockCustomer();

        when(bookingRepository
                .findByCustomerIdOrderByBookingTimeDesc(1L))
                .thenReturn(List.of(booking));


        List<Booking> result =
                bookingService.getCustomerBookings(EMAIL);


        assertNotNull(result);

        assertEquals(1, result.size());

        assertEquals(101L, result.get(0).getId());

        verify(bookingRepository)
                .findByCustomerIdOrderByBookingTimeDesc(1L);
    }


    /* =====================================
       TEST 18: CANCEL PENDING BOOKING
    ===================================== */

    @Test
    void testCancelBookingSuccess() {

        mockCustomer();

        when(bookingRepository.findByIdForUpdate(101L))
                .thenReturn(Optional.of(booking));


        bookingService.cancelBooking(101L, EMAIL);


        assertEquals(
                BookingStatus.CANCELLED,
                booking.getStatus());

        verify(bookingRepository)
                .save(booking);
    }


    /* =====================================
       TEST 19: INVALID BOOKING ID
    ===================================== */

    @Test
    void testInvalidBookingId() {

        mockCustomer();

        assertThrows(
                BadRequestException.class,
                () -> bookingService.cancelBooking(
                        -1L, EMAIL));

        verifyNoInteractions(bookingRepository);
    }


    /* =====================================
       TEST 20: BOOKING NOT FOUND
    ===================================== */

    @Test
    void testBookingNotFound() {

        mockCustomer();

        when(bookingRepository.findByIdForUpdate(101L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.cancelBooking(
                        101L, EMAIL));

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 21: UNAUTHORIZED CANCELLATION
    ===================================== */

    @Test
    void testCancelAnotherCustomerBooking() {

        mockCustomer();

        User anotherCustomer = new User();

        anotherCustomer.setId(2L);
        anotherCustomer.setRole(Role.CUSTOMER);

        booking.setCustomer(anotherCustomer);

        when(bookingRepository.findByIdForUpdate(101L))
                .thenReturn(Optional.of(booking));

        assertThrows(
                UnauthorizedActionException.class,
                () -> bookingService.cancelBooking(
                        101L, EMAIL));

        assertEquals(
                BookingStatus.PENDING,
                booking.getStatus());

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }


    /* =====================================
       TEST 22: CANCEL COMPLETED BOOKING
    ===================================== */

    @Test
    void testCancelCompletedBooking() {

        mockCustomer();

        booking.setStatus(BookingStatus.COMPLETED);

        when(bookingRepository.findByIdForUpdate(101L))
                .thenReturn(Optional.of(booking));

        assertThrows(
                BadRequestException.class,
                () -> bookingService.cancelBooking(
                        101L, EMAIL));

        assertEquals(
                BookingStatus.COMPLETED,
                booking.getStatus());

        verify(bookingRepository, never())
                .save(any(Booking.class));
    }
}