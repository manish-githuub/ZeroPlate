
package com.zeroplate.dto;

public class ForecastResponse {

    private Long mealId;
    private String mealType;
    private long yesVotes;
    private int historicalMealsUsed;
    private double historicalConsumptionRatio;
    private int predictedServings;
    private String recommendation;

    public ForecastResponse(
            Long mealId,
            String mealType,
            long yesVotes,
            int historicalMealsUsed,
            double historicalConsumptionRatio,
            int predictedServings,
            String recommendation
    ) {
        this.mealId = mealId;
        this.mealType = mealType;
        this.yesVotes = yesVotes;
        this.historicalMealsUsed = historicalMealsUsed;
        this.historicalConsumptionRatio = historicalConsumptionRatio;
        this.predictedServings = predictedServings;
        this.recommendation = recommendation;
    }

    public Long getMealId() {
        return mealId;
    }

    public String getMealType() {
        return mealType;
    }

    public long getYesVotes() {
        return yesVotes;
    }

    public int getHistoricalMealsUsed() {
        return historicalMealsUsed;
    }

    public double getHistoricalConsumptionRatio() {
        return historicalConsumptionRatio;
    }

    public int getPredictedServings() {
        return predictedServings;
    }

    public String getRecommendation() {
        return recommendation;
    }
}