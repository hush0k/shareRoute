package com.hush0k.shareRoute.route.internal.domain;

import com.hush0k.shareRoute.route.internal.enums.AccommodationType;
import com.hush0k.shareRoute.route.internal.enums.MealPlan;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "apartment", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class Apartment extends PointsOfRoute {

    @Column(name = "number_of_nights")
    private Integer numberOfNights;

    @Column(name = "number_of_guests")
    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_plan")
    private MealPlan mealPlan;

    @Enumerated(EnumType.STRING)
    @Column(name = "accommodation_type")
    private AccommodationType accommodationType;
}
