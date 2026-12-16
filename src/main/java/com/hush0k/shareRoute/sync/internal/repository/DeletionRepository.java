package com.hush0k.shareRoute.sync.internal.repository;

import com.hush0k.shareRoute.sync.internal.domain.Deletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface DeletionRepository extends JpaRepository<Deletion, UUID> {

    @Query("select d from Deletion d where d.ownerId = :ownerId and d.deletedAt > :since")
    List<Deletion> findByOwnerIdSince(@Param("ownerId") UUID ownerId, @Param("since") Instant since);
}
