package com.hush0k.shareRoute.route.internal.domain;

import com.hush0k.shareRoute.route.internal.enums.FoodPlaceType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "food", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class Food extends PointsOfRoute {

    @Enumerated(EnumType.STRING)
    @Column(name = "food_place_type")
    private FoodPlaceType foodPlaceType;

    @Column(name = "food")
    private String food;

    @Column(name = "rating")
    private Integer rating;
}
