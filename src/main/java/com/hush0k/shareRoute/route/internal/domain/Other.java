package com.hush0k.shareRoute.route.internal.domain;

import com.hush0k.shareRoute.route.internal.enums.OtherExpenseType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "other", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class Other extends PointsOfRoute {

    @Enumerated(EnumType.STRING)
    @Column(name = "other_expense_type")
    private OtherExpenseType otherExpenseType;
}
