package com.hush0k.shareRoute.route.internal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "ticket", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class Ticket extends PointsOfRoute {

    @Column(name = "quantity", nullable = false)
    private int quantity = 1;

    @Column(name = "total_price")
    private BigDecimal totalPrice;
}
