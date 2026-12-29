package com.zeroplate.service;

import com.zeroplate.dto.ForecastResponse;
import com.zeroplate.entity.*;
import com.zeroplate.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DemandForecastServiceTest {

    private static final Long TARGET_MEAL_ID = 1L;
    private static final String MANAGER_EMAIL = "manager@test.com";

    @Mock
    private MealRepository mealRepository;

    @Mock
    private MealVoteRepository voteRepository;

    @Mock
    private FoodConsumptionRepository consumptionRepository;

    @Mock
    private MealAttendanceRepository attendanceRepository;

    @InjectMocks
    private DemandForecastService forecastService;

    private Meal targetMeal;
    private User manager;

    @BeforeEach
    void setUp() {
        manager = new User(
                "Test Manager", MANAGER_EMAIL,
                "password123", UserRole.MANAGER);

        targetMeal = new Meal();
        targetMeal.setTitle("Forecast Test Dinner");
        targetMeal.setMealDate(LocalDate.now().plusDays(7));
        targetMeal.setMealType(MealType.DINNER);
        targetMeal.setVotingDeadline(LocalDateTime.now().plusHours(2));
        targetMeal.setCreatedBy(manager);
        targetMeal.setStatus(MealStatus.OPEN);

        when(mealRepository.findById(TARGET_MEAL_ID))
                .thenReturn(Optional.of(targetMeal));
    }

    @Test
    void zeroYesVotesPredictsZeroWithHistoricalData() {
        Meal history = addEligibleHistory(101L, 1, 4, 1, 10, 2);
        stubForecast(0L, List.of(history));

        ForecastResponse response = generateForecast();

        assertEquals(0L, response.getYesVotes());
        assertEquals(1, response.getHistoricalMealsUsed());
        assertEquals(1.6, response.getHistoricalConsumptionRatio(), 0.0001);
        assertEquals(0, response.getPredictedServings());
    }

    @Test
    void oneYesVoteUsesHistoricalFactorAndSafetyBuffer() {
        Meal history = addEligibleHistory(102L, 1, 4, 1, 10, 2);
        stubForecast(1L, List.of(history));

        ForecastResponse response = generateForecast();

        assertEquals(1.6, response.getHistoricalConsumptionRatio(), 0.0001);
        assertEquals(2, response.getPredictedServings());
        assertEquals(
                "Attendance and actual consumption-based forecast",
                response.getRecommendation());
    }

    @Test
    void threeYesVotesApplySafetyBufferAndCeilingRounding() {
        Meal history = addEligibleHistory(103L, 1, 4, 1, 10, 2);
        stubForecast(3L, List.of(history));

        ForecastResponse response = generateForecast();

        assertEquals(5.04, 3 * response.getHistoricalConsumptionRatio() * 1.05,
                0.0001);
        assertEquals(6, response.getPredictedServings());
    }

    @Test
    void fiveYesVotesApplySafetyBufferAndCeilingRounding() {
        Meal history = addEligibleHistory(104L, 1, 4, 1, 10, 2);
        stubForecast(5L, List.of(history));

        ForecastResponse response = generateForecast();

        assertEquals(8.4, 5 * response.getHistoricalConsumptionRatio() * 1.05,
                0.0001);
        assertEquals(9, response.getPredictedServings());
    }

    @Test
    void coldStartUsesTenPercentBufferWhenNoEligibleHistoryExists() {
        stubForecast(5L, List.of());

        ForecastResponse response = generateForecast();

        assertEquals(0, response.getHistoricalMealsUsed());
        assertEquals(0.0, response.getHistoricalConsumptionRatio(), 0.0001);
        assertEquals(6, response.getPredictedServings());
        assertEquals(
                "Cold-start estimate: historical attendance data unavailable",
                response.getRecommendation());
        verifyNoInteractions(consumptionRepository, attendanceRepository);
    }

    @Test
    void historyWithoutConsumptionIsExcluded() {
        Meal missingConsumption = historicalMeal(
                105L, 1, MealType.DINNER, MealStatus.CLOSED);
        when(consumptionRepository.findByMealId(105L))
                .thenReturn(Optional.empty());

        Meal eligible = addEligibleHistory(106L, 2, 4, 1, 10, 2);
        stubForecast(1L, List.of(missingConsumption, eligible));

        ForecastResponse response = generateForecast();

        assertEquals(1, response.getHistoricalMealsUsed());
        assertEquals(1.6, response.getHistoricalConsumptionRatio(), 0.0001);
        assertEquals(2, response.getPredictedServings());
        verify(attendanceRepository, never()).countByMealIdAndStatus(
                105L, AttendanceStatus.PRESENT);
        verify(attendanceRepository, never()).countByMealIdAndStatus(
                105L, AttendanceStatus.ABSENT);
    }

    @Test
    void historyWithoutAttendanceRecordsIsExcluded() {
        Meal history = historicalMeal(
                107L, 1, MealType.DINNER, MealStatus.CLOSED);
        stubConsumption(history, 10, 2);
        stubAttendance(history, 0, 0);
        stubForecast(3L, List.of(history));

        ForecastResponse response = generateForecast();

        assertEquals(0, response.getHistoricalMealsUsed());
        assertEquals(0.0, response.getHistoricalConsumptionRatio(), 0.0001);
        assertEquals(4, response.getPredictedServings());
    }

    @Test
    void historyWithZeroPresentAttendeesIsExcluded() {
        Meal history = historicalMeal(
                108L, 1, MealType.DINNER, MealStatus.CLOSED);
        stubConsumption(history, 10, 2);
        stubAttendance(history, 0, 5);
        stubForecast(3L, List.of(history));

        ForecastResponse response = generateForecast();

        assertEquals(0, response.getHistoricalMealsUsed());
        assertEquals(0.0, response.getHistoricalConsumptionRatio(), 0.0001);
        assertEquals(4, response.getPredictedServings());
    }

    @Test
    void historicalQueryRequestsOnlyClosedMeals() {
        stubForecast(1L, List.of());

        ForecastResponse response = generateForecast();

        assertEquals(0, response.getHistoricalMealsUsed());
        verify(mealRepository).findTop5ByMealTypeAndMealDateBeforeAndStatusOrderByMealDateDesc(
                MealType.DINNER,
                targetMeal.getMealDate(),
                MealStatus.CLOSED);
        verifyNoInteractions(consumptionRepository, attendanceRepository);
    }

    @Test
    void historicalQueryUsesTheTargetMealType() {
        targetMeal.setMealType(MealType.LUNCH);
        stubForecast(1L, List.of());

        generateForecast();

        verify(mealRepository).findTop5ByMealTypeAndMealDateBeforeAndStatusOrderByMealDateDesc(
                MealType.LUNCH,
                targetMeal.getMealDate(),
                MealStatus.CLOSED);
    }

    @Test
    void usesOnlyTheFiveMostRecentMealsReturnedByHistoricalQuery() {
        List<Meal> fiveMostRecent = new ArrayList<>();
        for (long id = 110L; id < 115L; id++) {
            fiveMostRecent.add(addEligibleHistory(
                    id, (int) (id - 109), 4, 1, 10, 2));
        }
        Meal sixthOlderMeal = historicalMeal(
                115L, 6, MealType.DINNER, MealStatus.CLOSED);
        stubForecast(5L, fiveMostRecent);

        ForecastResponse response = generateForecast();

        assertEquals(5, response.getHistoricalMealsUsed());
        assertEquals(9, response.getPredictedServings());
        for (Meal history : fiveMostRecent) {
            verify(consumptionRepository).findByMealId(history.getId());
        }
        verify(consumptionRepository, never())
                .findByMealId(sixthOlderMeal.getId());
        verify(mealRepository).findTop5ByMealTypeAndMealDateBeforeAndStatusOrderByMealDateDesc(
                MealType.DINNER,
                targetMeal.getMealDate(),
                MealStatus.CLOSED);
    }

    @Test
    void rejectForecastForClosedMeal() {
        targetMeal.setStatus(MealStatus.CLOSED);

        assertThrows(IllegalArgumentException.class, this::generateForecast);

        verify(voteRepository, never())
                .countByMealIdAndVote(any(), any());
    }

    @Test
    void rejectForecastForAnotherManagersMeal() {
        User anotherManager = new User(
                "Another Manager", "other@test.com",
                "password123", UserRole.MANAGER);

        assertThrows(
                org.springframework.security.authorization.AuthorizationDeniedException.class,
                () -> forecastService.generateForecast(
                        TARGET_MEAL_ID, anotherManager.getEmail()));

        verify(voteRepository, never())
                .countByMealIdAndVote(any(), any());
    }

    private ForecastResponse generateForecast() {
        return forecastService.generateForecast(TARGET_MEAL_ID, MANAGER_EMAIL);
    }

    private void stubForecast(long yesVotes, List<Meal> historicalMeals) {
        when(voteRepository.countByMealIdAndVote(
                TARGET_MEAL_ID, VoteType.YES))
                .thenReturn(yesVotes);
        when(mealRepository
                .findTop5ByMealTypeAndMealDateBeforeAndStatusOrderByMealDateDesc(
                        targetMeal.getMealType(),
                        targetMeal.getMealDate(),
                        MealStatus.CLOSED))
                .thenReturn(historicalMeals);
    }

    private Meal addEligibleHistory(
            long id,
            int daysBeforeTarget,
            int present,
            int absent,
            int prepared,
            int leftover) {
        Meal history = historicalMeal(
                id, daysBeforeTarget, targetMeal.getMealType(),
                MealStatus.CLOSED);
        stubConsumption(history, prepared, leftover);
        stubAttendance(history, present, absent);
        return history;
    }

    private Meal historicalMeal(
            long id,
            int daysBeforeTarget,
            MealType type,
            MealStatus status) {
        Meal history = new Meal();
        history.setTitle("Historical Meal " + id);
        history.setMealDate(targetMeal.getMealDate()
                .minusDays(daysBeforeTarget));
        history.setMealType(type);
        history.setVotingDeadline(history.getMealDate().atStartOfDay());
        history.setCreatedBy(manager);
        history.setStatus(status);
        ReflectionTestUtils.setField(history, "id", id);
        return history;
    }

    private void stubConsumption(
            Meal history,
            int preparedServings,
            int leftoverServings) {
        FoodConsumption consumption = new FoodConsumption();
        consumption.setMeal(history);
        consumption.setPreparedServings(preparedServings);
        consumption.setLeftoverServings(leftoverServings);
        consumption.setRecordedBy(manager);
        when(consumptionRepository.findByMealId(history.getId()))
                .thenReturn(Optional.of(consumption));
    }

    private void stubAttendance(Meal history, long present, long absent) {
        when(attendanceRepository.countByMealIdAndStatus(
                history.getId(), AttendanceStatus.PRESENT))
                .thenReturn(present);
        when(attendanceRepository.countByMealIdAndStatus(
                history.getId(), AttendanceStatus.ABSENT))
                .thenReturn(absent);
    }
}
