package com.hush0k.shareRoute.geography.internal.lookup;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.geography.internal.city.domain.City;
import com.hush0k.shareRoute.geography.internal.city.exceptions.CityCountryMismatchException;
import com.hush0k.shareRoute.geography.internal.city.exceptions.CityNotFoundException;
import com.hush0k.shareRoute.geography.internal.city.repository.CityRepository;
import com.hush0k.shareRoute.geography.internal.country.exceptions.CountryNotFoundException;
import com.hush0k.shareRoute.geography.internal.country.repository.CountryRepository;
import com.hush0k.shareRoute.geography.PlaceHit;
import com.hush0k.shareRoute.geography.PlaceSearchResult;
import com.hush0k.shareRoute.geography.PlaceType;
import com.hush0k.shareRoute.geography.internal.cityTranslation.domain.CityTranslation;
import com.hush0k.shareRoute.geography.internal.cityTranslation.repository.CityTranslationRepository;
import com.hush0k.shareRoute.geography.internal.countryTranslation.domain.CountryTranslation;
import com.hush0k.shareRoute.geography.internal.countryTranslation.repository.CountryTranslationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GeographyLookupService implements GeographyLookupPort {

    private final CountryTranslationRepository countryTranslationRepository;
    private final CityTranslationRepository cityTranslationRepository;

    private final CountryRepository countryRepository;
    private final CityRepository cityRepository;

    @Override
    public UUID resolveCountryId(UUID countryId, UUID cityId) {
        if (countryId != null && !countryRepository.existsById(countryId)) {
            throw new CountryNotFoundException(countryId);
        }
        if (cityId == null) {
            return countryId;
        }

        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new CityNotFoundException(cityId));
        UUID cityCountryId = city.getCountry().getId();
        if (countryId != null && !countryId.equals(cityCountryId)) {
            throw new CityCountryMismatchException(cityId, countryId);
        }
        return cityCountryId;
    }

    @Override
    public Map<UUID, String> isoCodesByCountryIds(Collection<UUID> countryIds) {
        return countryRepository.findAllById(countryIds).stream()
                .filter(c -> c.getIsoCode() != null)
                .collect(Collectors.toMap(c -> c.getId(), c -> c.getIsoCode()));
    }

    @Override
    public Map<UUID, UUID> countryIdsByCityIds(Collection<UUID> cityIds) {
        return cityRepository.findAllById(cityIds).stream()
                .collect(Collectors.toMap(c -> c.getId(), c -> c.getCountry().getId()));
    }

    @Override
    public PlaceSearchResult searchPlaces(String query, String language, int limit) {
        String q = query.trim();
        Page<CountryTranslation> countries = countryTranslationRepository.searchByName(language, q, PageRequest.of(0, limit));
        List<PlaceHit> items = new ArrayList<>(countries.getContent().stream()
                .map(t -> new PlaceHit(t.getCountry().getId(), PlaceType.COUNTRY, t.getName(), null))
                .toList());

        Page<CityTranslation> cities = cityTranslationRepository.searchByName(language, q, PageRequest.of(0, limit));
        for (CityTranslation t : cities.getContent()) {
            if (items.size() >= limit) {
                break;
            }
            String countryName = countryTranslationRepository
                    .findByCountryIdAndLanguageCode(t.getCity().getCountry().getId(), language)
                    .map(CountryTranslation::getName)
                    .orElse(null);
            items.add(new PlaceHit(t.getCity().getId(), PlaceType.CITY, t.getName(), countryName));
        }
        return new PlaceSearchResult(items, countries.getTotalElements() + cities.getTotalElements());
    }
}
