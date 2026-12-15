package com.hush0k.shareRoute.route.internal.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "route_media", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class RouteMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "route_id", nullable = false, updatable = false)
    private UUID routeId;

    @Column(name = "full_url", nullable = false)
    private String fullUrl;

    @Column(name = "thumb_url", nullable = false)
    private String thumbUrl;

    @Column(name = "position", nullable = false)
    private Integer position;
}
