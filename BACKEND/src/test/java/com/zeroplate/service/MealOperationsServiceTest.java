
package com.zeroplate.service;

import com.zeroplate.dto.*;
import com.zeroplate.entity.*;
import com.zeroplate.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealOperationsServiceTest {

    @Mock
    private MealRepository mealRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MealAttendanceRepository attendanceRepository;

    @Mock
    private FoodConsumptionRepository consumptionRepository;

    @InjectMocks
    private MealOperationsService operationsService;

    private Meal meal;
    private User manager;
    private User student;

    @BeforeEach
    void setUp() {
        manager = new User(
                "Test Manager", "manager@test.com",
                "password123", UserRole.MANAGER);

        student = new User(
                "Test Student", "student@test.com",
                "password123", UserRole.STUDENT);

        meal = new Meal();
        meal.setTitle("Test Lunch");
        meal.setMealDate(LocalDate.now().plusDays(1));
        meal.setMealType(MealType.LUNCH);
        meal.setCreatedBy(manager);
        meal.setStatus(MealStatus.OPEN);
    }

    @Test
    void markAttendanceSuccessfully() {
        CreateAttendanceRequest request = new CreateAttendanceRequest();
        request.setStudentId(4L);
        request.setStatus(AttendanceStatus.PRESENT);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(manager.getEmail()))
                .thenReturn(Optional.of(manager));
        when(userRepository.findById(4L))
                .thenReturn(Optional.of(student));
        when(attendanceRepository.findByMealIdAndStudentId(1L, null))
                .thenReturn(Optional.empty());
        when(attendanceRepository.save(any(MealAttendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = operationsService.markAttendance(
                1L, request, manager.getEmail());

        assertEquals(AttendanceStatus.PRESENT, response.getStatus());
    }

    @Test
    void rejectAttendanceForCancelledMeal() {
        meal.setStatus(MealStatus.CANCELLED);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(manager.getEmail()))
                .thenReturn(Optional.of(manager));

        CreateAttendanceRequest request = new CreateAttendanceRequest();

        assertThrows(IllegalArgumentException.class,
                () -> operationsService.markAttendance(
                        1L, request, manager.getEmail()));

        verify(attendanceRepository, never())
                .save(any(MealAttendance.class));
    }

    @Test
    void rejectAttendanceForNonStudent() {
        User anotherManager = new User(
                "Another Manager", "other@test.com",
                "password123", UserRole.MANAGER);

        CreateAttendanceRequest request = new CreateAttendanceRequest();
        request.setStudentId(5L);
        request.setStatus(AttendanceStatus.PRESENT);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(manager.getEmail()))
                .thenReturn(Optional.of(manager));
        when(userRepository.findById(5L))
                .thenReturn(Optional.of(anotherManager));

        assertThrows(IllegalArgumentException.class,
                () -> operationsService.markAttendance(
                        1L, request, manager.getEmail()));
    }

    @Test
    void recordConsumptionSuccessfully() {
        FoodConsumptionRequest request = new FoodConsumptionRequest();
        request.setPreparedServings(100);
        request.setLeftoverServings(15);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(manager.getEmail()))
                .thenReturn(Optional.of(manager));
        when(consumptionRepository.findByMealId(1L))
                .thenReturn(Optional.empty());
        when(consumptionRepository.save(any(FoodConsumption.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = operationsService.recordConsumption(
                1L, request, manager.getEmail());

        assertEquals(85, response.getConsumedServings());
    }

    @Test
    void rejectLeftoverGreaterThanPrepared() {
        FoodConsumptionRequest request = new FoodConsumptionRequest();
        request.setPreparedServings(100);
        request.setLeftoverServings(120);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(manager.getEmail()))
                .thenReturn(Optional.of(manager));

        assertThrows(IllegalArgumentException.class,
                () -> operationsService.recordConsumption(
                        1L, request, manager.getEmail()));

        verify(consumptionRepository, never())
                .save(any(FoodConsumption.class));
    }
}
