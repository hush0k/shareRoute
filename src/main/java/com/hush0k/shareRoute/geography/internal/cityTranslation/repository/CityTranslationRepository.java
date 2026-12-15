package com.hush0k.shareRoute.geography.internal.cityTranslation.repository;

import java.util.UUID;

import com.hush0k.shareRoute.geography.internal.cityTranslation.domain.CityTranslation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CityTranslationRepository extends JpaRepository<CityTranslation, UUID> {
    @Query("select t from CityTranslation t join fetch t.city " +
            "where t.city.id = :cityId and t.languageCode = :lang")
    Optional<CityTranslation> findByCityIdAndLanguageCode(@Param("cityId") UUID cityId,
                                                          @Param("lang") String languageCode);

    @Query(value = "select t from CityTranslation t join fetch t.city where t.languageCode = :lang",
            countQuery = "select count(t) from CityTranslation t where t.languageCode = :lang")
    Page<CityTranslation> findAllByLang(@Param("lang") String languageCode, Pageable pageable);

    @Query(value = "select t from CityTranslation t join fetch t.city c " +
            "where t.languageCode = :lang and c.country.id = :countryId",
            countQuery = "select count(t) from CityTranslation t " +
                    "where t.languageCode = :lang and t.city.country.id = :countryId")
    Page<CityTranslation> findAllByLangAndCountryId(@Param("lang") String languageCode,
                                                    @Param("countryId") UUID countryId,
                                                    Pageable pageable);

    @Query(value = "select t from CityTranslation t join fetch t.city c join fetch c.country where t.languageCode = :lang " +
            "and lower(t.name) like lower(concat('%', :q, '%')) " +
            "order by case when lower(t.name) like lower(concat(:q, '%')) then 0 else 1 end, t.name",
            countQuery = "select count(t) from CityTranslation t where t.languageCode = :lang " +
                    "and lower(t.name) like lower(concat('%', :q, '%'))")
    Page<CityTranslation> searchByName(@Param("lang") String languageCode, @Param("q") String query, Pageable pageable);
}
