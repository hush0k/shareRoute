package com.hush0k.shareRoute.route.internal.domain;

import com.hush0k.shareRoute.route.internal.enums.Difficulty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Table(name="route")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name="name")
    private String name;

    @Column(name="user_id")
    private UUID userId;

    @Column(name="difficulty")
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @Column(name="country_id")
    private

}
