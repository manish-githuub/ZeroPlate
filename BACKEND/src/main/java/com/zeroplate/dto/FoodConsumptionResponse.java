
package com.zeroplate.dto;

import com.zeroplate.entity.FoodConsumption;
import java.time.LocalDateTime;

public class FoodConsumptionResponse {

    private Long id;
    private Long mealId;
    private Integer preparedServings;
    private Integer leftoverServings;
    private Integer consumedServings;
    private Long recordedBy;
    private LocalDateTime recordedAt;

    public FoodConsumptionResponse(FoodConsumption consumption) {
        this.id = consumption.getId();
        this.mealId = consumption.getMeal().getId();
        this.preparedServings = consumption.getPreparedServings();
        this.leftoverServings = consumption.getLeftoverServings();
        this.consumedServings = consumption.getConsumedServings();
        this.recordedBy = consumption.getRecordedBy().getId();
        this.recordedAt = consumption.getRecordedAt();
    }

    public Long getId() { return id; }
    public Long getMealId() { return mealId; }
    public Integer getPreparedServings() { return preparedServings; }
    public Integer getLeftoverServings() { return leftoverServings; }
    public Integer getConsumedServings() { return consumedServings; }
    public Long getRecordedBy() { return recordedBy; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}
