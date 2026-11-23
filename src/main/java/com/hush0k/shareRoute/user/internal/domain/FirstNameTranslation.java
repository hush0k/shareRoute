package com.hush0k.shareRoute.user.internal.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "first_name_translation", schema = "reference")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FirstNameTranslation {
    @Id
    private UUID id;

    @Column(name = "first_name_group_id")
    private Integer firstNameGroupId;

    @Column(name = "language_code")
    private String languageCode;

    private String value;
}
