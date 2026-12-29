
package com.zeroplate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "food_consumption")
public class FoodConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_id", nullable = false, unique = true)
    private Meal meal;

    @Column(nullable = false)
    private Integer preparedServings;

    @Column(nullable = false)
    private Integer leftoverServings;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Meal getMeal() {
        return meal;
    }

    public void setMeal(Meal meal) {
        this.meal = meal;
    }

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

    public User getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(User recordedBy) {
        this.recordedBy = recordedBy;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public Integer getConsumedServings() {
        return preparedServings - leftoverServings;
    }
}
