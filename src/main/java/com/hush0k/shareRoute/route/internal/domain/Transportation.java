package com.hush0k.shareRoute.route.internal.domain;

import com.hush0k.shareRoute.route.internal.enums.FuelType;
import com.hush0k.shareRoute.route.internal.enums.TransportType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "transportation", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class Transportation extends PointsOfRoute {

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type")
    private TransportType transportType;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type")
    private FuelType fuelType;

    @Column(name = "city_from_id")
    private UUID cityFromId;

    @Column(name = "city_to_id")
    private UUID cityToId;

    @Column(name = "is_round_trip", nullable = false)
    private boolean roundTrip;

    @Column(name = "distance_km")
    private Integer distanceKm;
}
