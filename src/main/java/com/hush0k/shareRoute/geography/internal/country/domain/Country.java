package com.hush0k.shareRoute.geography.internal.country.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name="country", schema = "geography")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "iso_code")
    private String isoCode;

    @Column(name = "phone_code")
    private String phoneCode;

    @Column(name = "currency")
    private String currency;

}
