package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.TestcontainersConfiguration;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.TripFilter;
import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripTag;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
import com.hush0k.shareRoute.companion.internal.repository.CompanionRequestRepository;
import com.hush0k.shareRoute.companion.internal.repository.CompanionTripRepository;
import com.hush0k.shareRoute.followers.FollowersLookupPort;
import com.hush0k.shareRoute.notification.internal.domain.Notification;
import com.hush0k.shareRoute.notification.internal.repository.NotificationRepository;
import com.hush0k.shareRoute.notification.internal.service.NotificationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs the trip list / facets / mutual-friends / notification-count queries against a real PostGIS database. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class CompanionTripQueryIT {

    @Autowired CompanionTripService tripService;
    @Autowired CompanionTripRepository tripRepository;
    @Autowired CompanionRequestRepository requestRepository;
    @Autowired FollowersLookupPort followersLookupPort;
    @Autowired NotificationRepository notificationRepository;
    @Autowired NotificationService notificationService;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;

    final UUID author = UUID.randomUUID();
    final UUID kz = UUID.randomUUID();
    final UUID kg = UUID.randomUUID();
    CompanionTrip hike, sea, past;

    @BeforeEach
    void seed() {
        LocalDate d = LocalDate.now();
        hike = trip("Kolsai lakes", "Almaty", kz, 30_000, 4, d.plusDays(10), d.plusDays(14),
                TripTransportType.PERSONAL_CAR, Set.of(TripTag.HIKING, TripTag.MOUNTAINS));
        sea = trip("Issyk-Kul", "Bishkek", kg, 80_000, 3, d.plusDays(30), d.plusDays(35),
                TripTransportType.PLANE, Set.of(TripTag.SEA));
        trip("issyk-kul", "Osh", kg, null, 2, d.plusDays(40), d.plusDays(41), TripTransportType.TRAIN, Set.of());
        past = trip("Old trip", "Almaty", kz, 1, 2, d.minusDays(10), d.minusDays(5), TripTransportType.TRAIN, Set.of());
        hike.getTransportTypes().add(TripTransportType.WALKING);
        em.flush();
    }

    private CompanionTrip trip(String destination, String origin, UUID country, Integer budget, int people,
                               LocalDate from, LocalDate to, TripTransportType transport, Set<TripTag> tags) {
        return tripRepository.save(CompanionTrip.builder().userId(author).originLat(43).originLng(76).originName(origin)
                .destination(destination).startDate(from).endDate(to).peopleCount(people).transportType(transport)
                .transportTypes(new java.util.HashSet<>(Set.of(transport))).countryId(country)
                .budgetPerPerson(budget).tags(new java.util.HashSet<>(tags)).build());
    }

    private static TripFilter filter() {
        return new TripFilter(null, null, null, null, null, null, null, null, null, null);
    }

    private List<String> names(TripFilter f, Sort sort) {
        return tripService.search(f, PageRequest.of(0, 20, sort), null).content().stream()
                .map(t -> t.destination()).toList();
    }

    @Test
    void publicListHidesPastTripsAndSortsByStart() {
        assertThat(names(filter(), Sort.unsorted())).containsExactly("Kolsai lakes", "Issyk-Kul", "issyk-kul");
    }

    @Test
    void filtersCombine() {
        LocalDate d = LocalDate.now();
        assertThat(names(new TripFilter(null, List.of(kg), null, null, null, null, null, null, null, null), Sort.unsorted()))
                .containsExactly("Issyk-Kul", "issyk-kul");
        assertThat(names(new TripFilter("ALMATY", null, null, null, null, null, null, null, null, null), Sort.unsorted()))
                .containsExactly("Kolsai lakes");
        assertThat(names(new TripFilter(null, null, null, null, 20_000, 50_000, null, null, null, null), Sort.unsorted()))
                .containsExactly("Kolsai lakes");
        assertThat(names(new TripFilter(null, null, d.plusDays(12), d.plusDays(31), null, null, null, null, null, null), Sort.unsorted()))
                .containsExactly("Kolsai lakes", "Issyk-Kul");
        assertThat(names(new TripFilter(null, null, null, null, null, null, null, List.of(TripTransportType.WALKING), null, null), Sort.unsorted()))
                .containsExactly("Kolsai lakes");
        assertThat(names(new TripFilter(null, null, null, null, null, null, null, null, List.of(TripTag.SEA, TripTag.HIKING), null), Sort.unsorted()))
                .containsExactly("Kolsai lakes", "Issyk-Kul");
    }

    @Test
    void sortByBudget() {
        assertThat(names(filter(), Sort.by("budgetPerPerson"))).containsExactly("Kolsai lakes", "Issyk-Kul", "issyk-kul");
        assertThat(names(filter(), Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("password"))))
                .hasSize(3); // an unknown sort property is ignored instead of failing
    }

    @Test
    void freeSeatsCountAcceptedCompanions() {
        // "sea" has 3 places: author + 2 free; one accepted leaves 1
        requestRepository.save(CompanionRequest.builder().tripId(sea.getId()).tripOwnerId(author)
                .requesterId(UUID.randomUUID()).contact("c").status(JoinRequestStatus.ACCEPTED).build());
        em.flush();

        assertThat(names(new TripFilter(null, null, null, null, null, null, 2, null, null, null), Sort.unsorted()))
                .containsExactly("Kolsai lakes");
        assertThat(names(new TripFilter(null, null, null, null, null, null, 1, null, null, null), Sort.unsorted()))
                .containsExactly("Kolsai lakes", "Issyk-Kul", "issyk-kul");
        assertThat(tripService.get(sea.getId(), null).acceptedMembers()).hasSize(0); // user not in users table
    }

    @Test
    void mineIncludesPastTrips() {
        assertThat(names(new TripFilter(null, null, null, null, null, null, null, null, null, author), Sort.unsorted()))
                .hasSize(4);
        assertThat(names(new TripFilter(null, null, null, null, null, null, null, null, null, UUID.randomUUID()), Sort.unsorted()))
                .isEmpty();
    }

    @Test
    void facetsIgnoreOwnCountryFilterButHonourOthers() {
        var all = tripService.countryFacets(filter());
        assertThat(all).extracting(f -> f.countryId(), f -> f.count()).containsExactly(
                org.assertj.core.groups.Tuple.tuple(kg, 2L), org.assertj.core.groups.Tuple.tuple(kz, 1L));

        var cheap = tripService.countryFacets(new TripFilter(null, List.of(kg), null, null, null, 50_000, null, null, null, null));
        assertThat(cheap).extracting(f -> f.countryId(), f -> f.count())
                .containsExactly(org.assertj.core.groups.Tuple.tuple(kz, 1L));
    }

    @Test
    void popularDestinationsGroupCaseInsensitively() {
        var popular = tripService.popularDestinations(5);
        assertThat(popular.get(0).destination()).isEqualToIgnoringCase("issyk-kul");
        assertThat(popular.get(0).count()).isEqualTo(2);
        assertThat(popular).hasSize(2);
    }

    @Test
    void mutualFollowCountsPeopleViewerFollowsWhoFollowAuthor() {
        UUID viewer = UUID.randomUUID(), friend1 = UUID.randomUUID(), friend2 = UUID.randomUUID(), stranger = UUID.randomUUID();
        follow(viewer, friend1);
        follow(viewer, friend2);
        follow(friend1, author);
        follow(friend2, author);
        follow(stranger, author);

        assertThat(followersLookupPort.mutualFollowCounts(viewer, List.of(author))).containsEntry(author, 2L);
        assertThat(followersLookupPort.mutualFollowCounts(stranger, List.of(author))).isEmpty();
    }

    private void follow(UUID follower, UUID following) {
        jdbc.update("insert into followers.followers (id, follower_id, following_id, created_at) values (gen_random_uuid(), ?, ?, now())",
                follower, following);
    }

    @Test
    void notificationCountsAndTypeFilter() {
        UUID me = UUID.randomUUID();
        notification(me, Type.POST_LIKE, false);
        notification(me, Type.POST_LIKE, true);
        notification(me, Type.JOIN_REQUEST, false);
        em.flush();

        var counts = notificationService.counts(me);
        assertThat(counts.total()).isEqualTo(3);
        assertThat(counts.unread()).isEqualTo(2);
        assertThat(counts.groups().get(com.hush0k.shareRoute.notification.internal.enums.NotificationGroup.LIKES).total()).isEqualTo(2);

        var companions = notificationService.getNotifications(me, false,
                com.hush0k.shareRoute.notification.internal.enums.NotificationGroup.COMPANIONS.types(), PageRequest.of(0, 10));
        assertThat(companions.content()).hasSize(1);
        assertThat(companions.content().get(0).requestStatus()).isEqualTo("WITHDRAWN");
    }

    private void notification(UUID recipient, Type type, boolean read) {
        notificationRepository.save(Notification.builder().recipientId(recipient).type(type)
                .targetType(TargetType.POST).targetId(UUID.randomUUID()).refId(UUID.randomUUID()).read(read).build());
    }
}
