
package com.zeroplate.repository;

import com.zeroplate.entity.FoodConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FoodConsumptionRepository
        extends JpaRepository<FoodConsumption, Long> {

    Optional<FoodConsumption> findByMealId(Long mealId);
}
