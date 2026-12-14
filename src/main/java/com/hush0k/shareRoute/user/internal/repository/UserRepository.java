package com.hush0k.shareRoute.user.internal.repository;

import com.hush0k.shareRoute.user.internal.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    @Query("select u from User u where lower(u.nickname) = lower(:nickname)")
    Optional<User> findByNickname(@Param("nickname") String nickname);

    @Query("select count(u) > 0 from User u where lower(u.nickname) = lower(:nickname)")
    boolean existsByNickname(@Param("nickname") String nickname);

    @Query("select u.id from User u where u.completeRegistration = true and u.id not in :excluded " +
            "order by u.exp desc, u.created_at desc")
    List<UUID> findTopIds(@Param("excluded") Collection<UUID> excluded, Pageable pageable);

    @Query(value = "select u from User u where u.completeRegistration = true and (" +
            "lower(u.nickname) like lower(concat('%', :q, '%')) " +
            "or lower(concat(coalesce(u.firstName, ''), ' ', coalesce(u.lastName, ''))) like lower(concat('%', :q, '%'))) " +
            "order by case when lower(u.nickname) like lower(concat(:q, '%')) then 0 else 1 end, u.exp desc",
            countQuery = "select count(u) from User u where u.completeRegistration = true and (" +
                    "lower(u.nickname) like lower(concat('%', :q, '%')) " +
                    "or lower(concat(coalesce(u.firstName, ''), ' ', coalesce(u.lastName, ''))) like lower(concat('%', :q, '%')))")
    Page<User> search(@Param("q") String query, Pageable pageable);
}
