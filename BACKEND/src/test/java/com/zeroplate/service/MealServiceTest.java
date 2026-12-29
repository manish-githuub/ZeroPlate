
package com.zeroplate.service;

import com.zeroplate.dto.CreateMealRequest;
import com.zeroplate.dto.UpdateMealRequest;
import com.zeroplate.dto.MealResponse;
import com.zeroplate.entity.*;
import com.zeroplate.exception.DuplicateMealException;
import com.zeroplate.repository.MealRepository;
import com.zeroplate.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealServiceTest {

    @Mock
    private MealRepository mealRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MealService mealService;

    private final String managerEmail = "manager@example.com";
    private final String studentEmail = "student@example.com";

    private User createManager() {
        return new User(
                "Test Manager",
                managerEmail,
                "hashedPassword",
                UserRole.MANAGER
        );
    }

    private User createStudent() {
        return new User(
                "Test Student",
                studentEmail,
                "hashedPassword",
                UserRole.STUDENT
        );
    }

    private Meal createMeal(User manager, MealStatus status) {
        Meal meal = new Meal();
        meal.setTitle("Test Lunch");
        meal.setDescription("Rice and Dal");
        meal.setMealDate(LocalDate.now().plusDays(2));
        meal.setMealType(MealType.LUNCH);
        meal.setVotingDeadline(LocalDateTime.now().plusDays(1));
        meal.setCreatedBy(manager);
        meal.setStatus(status);
        return meal;
    }

    private CreateMealRequest createRequest() {
        CreateMealRequest request = new CreateMealRequest();
        request.setTitle("Test Lunch");
        request.setDescription("Rice and Dal");
        request.setMealDate(LocalDate.now().plusDays(2));
        request.setMealType(MealType.LUNCH);
        request.setVotingDeadline(LocalDateTime.now().plusDays(1));
        return request;
    }

    private UpdateMealRequest updateRequest() {
        UpdateMealRequest request = new UpdateMealRequest();
        request.setTitle("Updated Lunch");
        request.setDescription("Updated menu");
        request.setMealDate(LocalDate.now().plusDays(3));
        request.setMealType(MealType.LUNCH);
        request.setVotingDeadline(LocalDateTime.now().plusDays(2));
        return request;
    }

    @Test
    void managerCanCreateMeal() {
        User manager = createManager();
        CreateMealRequest request = createRequest();

        when(userRepository.findByEmail(managerEmail))
                .thenReturn(Optional.of(manager));

        when(mealRepository.existsByMealDateAndMealType(
                any(), any())).thenReturn(false);

        when(mealRepository.save(any(Meal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MealResponse response =
                mealService.createMeal(request, managerEmail);

        assertNotNull(response);
        assertEquals("Test Lunch", response.getTitle());
        verify(mealRepository).save(any(Meal.class));
    }

    @Test
    void studentCannotCreateMeal() {
        when(userRepository.findByEmail(studentEmail))
                .thenReturn(Optional.of(createStudent()));

        assertThrows(
                org.springframework.security.authorization.AuthorizationDeniedException.class,
                () -> mealService.createMeal(createRequest(), studentEmail)
        );

        verify(mealRepository, never()).save(any());
    }

    @Test
    void duplicateMealCannotBeCreated() {
        when(userRepository.findByEmail(managerEmail))
                .thenReturn(Optional.of(createManager()));

        when(mealRepository.existsByMealDateAndMealType(
                any(), any())).thenReturn(true);

        assertThrows(
                DuplicateMealException.class,
                () -> mealService.createMeal(
                        createRequest(), managerEmail)
        );

        verify(mealRepository, never()).save(any());
    }

    @Test
    void pastMealDateIsRejected() {
        CreateMealRequest request = createRequest();
        request.setMealDate(LocalDate.now().minusDays(1));

        when(userRepository.findByEmail(managerEmail))
                .thenReturn(Optional.of(createManager()));

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.createMeal(request, managerEmail)
        );
    }

    @Test
    void pastVotingDeadlineIsRejected() {
        CreateMealRequest request = createRequest();
        request.setVotingDeadline(LocalDateTime.now().minusMinutes(5));

        when(userRepository.findByEmail(managerEmail))
                .thenReturn(Optional.of(createManager()));

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.createMeal(request, managerEmail)
        );
    }

    @Test
    void deadlineAfterMealDateIsRejected() {
        CreateMealRequest request = createRequest();
        request.setMealDate(LocalDate.now().plusDays(1));
        request.setVotingDeadline(
                LocalDateTime.now().plusDays(2));

        when(userRepository.findByEmail(managerEmail))
                .thenReturn(Optional.of(createManager()));

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.createMeal(request, managerEmail)
        );
    }

    @Test
    void ownerCanUpdateMeal() {
        User manager = createManager();
        Meal meal = createMeal(manager, MealStatus.OPEN);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));

        when(mealRepository.existsByMealDateAndMealType(
                any(), any())).thenReturn(false);

        when(mealRepository.save(any(Meal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MealResponse response = mealService.updateMeal(
                1L, updateRequest(), managerEmail);

        assertEquals("Updated Lunch", response.getTitle());
        verify(mealRepository).save(meal);
    }

    @Test
    void anotherManagerCannotUpdateMeal() {
        User owner = createManager();
        Meal meal = createMeal(owner, MealStatus.OPEN);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));

        assertThrows(
                org.springframework.security.authorization.AuthorizationDeniedException.class,
                () -> mealService.updateMeal(
                        1L, updateRequest(), "other@example.com")
        );

        verify(mealRepository, never()).save(any());
    }

    @Test
    void closedMealCannotBeUpdated() {
        Meal meal = createMeal(createManager(), MealStatus.CLOSED);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.updateMeal(
                        1L, updateRequest(), managerEmail)
        );
    }

    @Test
    void cancelledMealCannotBeUpdated() {
        Meal meal = createMeal(createManager(), MealStatus.CANCELLED);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.updateMeal(
                        1L, updateRequest(), managerEmail)
        );
    }

    @Test
    void ownerCanCancelMeal() {
        Meal meal = createMeal(createManager(), MealStatus.OPEN);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));

        when(mealRepository.save(any(Meal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MealResponse response =
                mealService.cancelMeal(1L, managerEmail);

        assertEquals(MealStatus.CANCELLED, response.getStatus());
    }

    @Test
    void alreadyCancelledMealCannotBeCancelledAgain() {
        Meal meal = createMeal(createManager(), MealStatus.CANCELLED);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.cancelMeal(1L, managerEmail)
        );

        verify(mealRepository, never()).save(any());
    }

    @Test
    void nonexistentMealThrowsException() {
        when(mealRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                java.util.NoSuchElementException.class,
                () -> mealService.getMealById(99L)
        );
    }

    @Test
    void getAllMealsReturnsMealList() {
        Meal meal = createMeal(createManager(), MealStatus.OPEN);

        when(mealRepository.findAll())
                .thenReturn(List.of(meal));

        List<MealResponse> result = mealService.getAllMeals();

        assertEquals(1, result.size());
        assertEquals("Test Lunch", result.get(0).getTitle());
    }

    @Test
    void getMealsByDateReturnsMatchingMeals() {
        LocalDate date = LocalDate.now().plusDays(2);
        Meal meal = createMeal(createManager(), MealStatus.OPEN);

        when(mealRepository.findByMealDate(date))
                .thenReturn(List.of(meal));

        List<MealResponse> result =
                mealService.getMealsByDate(date);

        assertEquals(1, result.size());
        verify(mealRepository).findByMealDate(date);
    }
}
