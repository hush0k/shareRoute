package com.hush0k.shareRoute.user.internal.service;

import com.hush0k.shareRoute.user.UserExpPort;
import com.hush0k.shareRoute.user.internal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.OptionalInt;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class UserExpService implements UserExpPort {

    private final UserRepository userRepository;

    @Override
    public OptionalInt addExp(UUID userId, int delta) {
        if (userRepository.addExp(userId, delta) == 0) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(userRepository.findExpById(userId));
    }

    @Override
    public void setRank(UUID userId, UUID rankId) {
        userRepository.updateRank(userId, rankId);
    }
}
