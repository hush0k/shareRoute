package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {

    Page<Route> findByUserId(UUID userId, Pageable pageable);

    @Query(value = "select r from Route r where lower(r.name) like lower(concat('%', :q, '%')) " +
            "order by case when lower(r.name) like lower(concat(:q, '%')) then 0 else 1 end, r.createdAt desc",
            countQuery = "select count(r) from Route r where lower(r.name) like lower(concat('%', :q, '%'))")
    Page<Route> search(@Param("q") String query, Pageable pageable);

    Page<Route> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("select r.countryId, count(r) from Route r where r.countryId in :ids group by r.countryId")
    List<Object[]> countByCountryIds(@Param("ids") Collection<UUID> ids);

    @Query("select r.cityId, count(r) from Route r where r.cityId in :ids group by r.cityId")
    List<Object[]> countByCityIds(@Param("ids") Collection<UUID> ids);
}
