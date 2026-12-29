
package com.zeroplate.service;

import com.zeroplate.dto.CastVoteRequest;
import com.zeroplate.entity.*;
import com.zeroplate.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MealVoteServiceTest {

    @Mock
    private MealVoteRepository voteRepository;

    @Mock
    private MealRepository mealRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MealVoteService voteService;

    private Meal meal;
    private User student;

    @BeforeEach
    void setUp() {
        student = new User(
                "Test Student", "student@test.com",
                "password123", UserRole.STUDENT);

        meal = new Meal();
        meal.setTitle("Test Lunch");
        meal.setMealDate(LocalDate.now().plusDays(1));
        meal.setMealType(MealType.LUNCH);
        meal.setVotingDeadline(LocalDateTime.now().plusHours(2));
        meal.setStatus(MealStatus.OPEN);
    }

    private CastVoteRequest request() {
        CastVoteRequest request = new CastVoteRequest();
        request.setVote(VoteType.YES);
        return request;
    }

    @Test
    void castVoteSuccessfully() {
        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(student.getEmail()))
                .thenReturn(Optional.of(student));
        when(voteRepository.findByMealIdAndStudentId(1L, null))
                .thenReturn(Optional.empty());
        when(voteRepository.save(any(MealVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = voteService.castVote(
                1L, request(), student.getEmail());

        assertEquals(VoteType.YES, response.getVote());
        verify(voteRepository).save(any(MealVote.class));
    }

    @Test
    void rejectVotingOnClosedMeal() {
        meal.setStatus(MealStatus.CLOSED);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(student.getEmail()))
                .thenReturn(Optional.of(student));

        assertThrows(IllegalArgumentException.class,
                () -> voteService.castVote(
                        1L, request(), student.getEmail()));

        verify(voteRepository, never()).save(any(MealVote.class));
    }

    @Test
    void rejectVotingAfterDeadline() {
        meal.setVotingDeadline(LocalDateTime.now().minusMinutes(1));

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(student.getEmail()))
                .thenReturn(Optional.of(student));

        assertThrows(IllegalArgumentException.class,
                () -> voteService.castVote(
                        1L, request(), student.getEmail()));
    }

    @Test
    void rejectManagerCastingVote() {
        User manager = new User(
                "Test Manager", "manager@test.com",
                "password123", UserRole.MANAGER);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(manager.getEmail()))
                .thenReturn(Optional.of(manager));

        assertThrows(IllegalArgumentException.class,
                () -> voteService.castVote(
                        1L, request(), manager.getEmail()));
    }

    @Test
    void updateExistingVoteInsteadOfCreatingNewOne() {
        MealVote existingVote = new MealVote();
        existingVote.setMeal(meal);
        existingVote.setStudent(student);
        existingVote.setVote(VoteType.NO);

        when(mealRepository.findById(1L))
                .thenReturn(Optional.of(meal));
        when(userRepository.findByEmail(student.getEmail()))
                .thenReturn(Optional.of(student));
        when(voteRepository.findByMealIdAndStudentId(1L, null))
                .thenReturn(Optional.of(existingVote));
        when(voteRepository.save(any(MealVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = voteService.castVote(
                1L, request(), student.getEmail());

        assertEquals(VoteType.YES, response.getVote());
        verify(voteRepository).save(existingVote);
    }
}
