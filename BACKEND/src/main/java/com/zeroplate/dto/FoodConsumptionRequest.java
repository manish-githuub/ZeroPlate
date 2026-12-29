
package com.zeroplate.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class FoodConsumptionRequest {

    @NotNull
    @PositiveOrZero
    private Integer preparedServings;

    @NotNull
    @PositiveOrZero
    private Integer leftoverServings;

    public Integer getPreparedServings() {
        return preparedServings;
    }

    public void setPreparedServings(Integer preparedServings) {
        this.preparedServings = preparedServings;
    }

    public Integer getLeftoverServings() {
        return leftoverServings;
    }

    public void setLeftoverServings(Integer leftoverServings) {
        this.leftoverServings = leftoverServings;
    }
}
