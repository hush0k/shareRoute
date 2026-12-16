package com.hush0k.shareRoute.followers.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface FollowersRepository extends JpaRepository<Followers, UUID> {
    boolean existsByFollowerIdAndFollowingId(UUID followerId, UUID followingId);
    Page<Followers> findAllByFollowerId(UUID followerId, Pageable pageable);
    Page<Followers> findAllByFollowingId(UUID followingId, Pageable pageable);
    @Query("SELECT f.followingId FROM Followers f " +
            "WHERE f.followerId = :currentUserId AND f.followingId IN :followerIds")
    Set<UUID> findFollowingIdsAmong(@Param("currentUserId") UUID currentUserId,
                                    @Param("followerIds") List<UUID> followerIds);


    @Query("select f.followingId from Followers f where f.followerId = :userId")
    List<UUID> findFollowingIds(@Param("userId") UUID userId);

    long deleteByFollowerIdAndFollowingId(UUID followerId, UUID followingId);

    @Query("select f.followingId as userId, count(f) as followers from Followers f " +
            "where f.followingId in :userIds group by f.followingId")
    List<FollowersCount> countFollowersOf(@Param("userIds") Collection<UUID> userIds);

    /** For each of {@code userIds}, how many of the people {@code viewerId} follows follow it (userId / followers). */
    @Query("select f2.followingId as userId, count(f2) as followers from Followers f1, Followers f2 " +
            "where f1.followerId = :viewerId and f2.followerId = f1.followingId and f2.followingId in :userIds " +
            "group by f2.followingId")
    List<FollowersCount> countFollowedByViewerWhoFollow(@Param("viewerId") UUID viewerId,
                                                        @Param("userIds") Collection<UUID> userIds);

    /** People followed by the people {@code userId} follows, with how many of them follow each candidate. */
    @Query(value = """
            select f2.following_id as userId, count(*) as mutual
            from followers.followers f1
            join followers.followers f2 on f2.follower_id = f1.following_id
            where f1.follower_id = :userId
              and f2.following_id <> :userId
              and not exists (select 1 from followers.followers x
                              where x.follower_id = :userId and x.following_id = f2.following_id)
            group by f2.following_id
            order by mutual desc, f2.following_id
            limit :limit
            """, nativeQuery = true)
    List<MutualCount> findFriendsOfFriends(@Param("userId") UUID userId, @Param("limit") int limit);

    interface FollowersCount {
        UUID getUserId();
        long getFollowers();
    }

    interface MutualCount {
        UUID getUserId();
        long getMutual();
    }
}
