package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.companion.CompanionLookupPort;
import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.repository.CompanionRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanionLookupService implements CompanionLookupPort {

    private final CompanionRequestRepository requestRepository;

    @Override
    public Map<UUID, String> requestStatuses(Collection<UUID> requestIds) {
        if (requestIds.isEmpty()) return Map.of();
        return requestRepository.findAllById(requestIds).stream()
                .collect(Collectors.toMap(CompanionRequest::getId, r -> r.getStatus().name()));
    }
}
