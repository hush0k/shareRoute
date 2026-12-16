package com.hush0k.shareRoute.companion.internal.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One step of the draft route plan; its position in the list is the order. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TripPlanStep {

    @Column(name = "title", nullable = false)
    private String title;
}
