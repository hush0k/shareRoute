package com.hush0k.shareRoute.gamefication.internal.rank.repository;

import java.util.Optional;
import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.rank.domain.Rank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RankRepository extends JpaRepository<Rank, UUID> {

    /** The highest rank whose exp threshold is reached with {@code exp}. */
    Optional<Rank> findFirstByExpLessThanEqualOrderByExpDesc(Integer exp);
}
