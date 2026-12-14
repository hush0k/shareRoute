package com.hush0k.shareRoute.user.internal.service;

import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.user.UserSearchResult;
import com.hush0k.shareRoute.user.internal.UserMapper;
import com.hush0k.shareRoute.user.internal.domain.User;
import com.hush0k.shareRoute.user.internal.dto.response.UserResponseDto;
import com.hush0k.shareRoute.user.internal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserLookupService implements UserLookupPort {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserService userService;

    @Override
    public List<UserBriefDto> findBriefByUserId(List<java.util.UUID> userId) {
        return userRepository.findAllById(userId).stream()
                .map(userMapper::toUserBriefDto)
                .toList();
    }

    @Override
    public UserBriefDto getUserById(UUID  userId) {
        User user = userService.getUserById(userId);
        return userMapper.toUserBriefDto(user);
    }

    @Override
    public boolean isEmailExists(String email) {
        return userService.getUserByEmailWithoutException(email).isPresent();
    }

    @Override
    public boolean isNicknameExists(String nickname) {
        return userRepository.existsByNickname(nickname);
    }

    @Override
    public UUID getUserIdByNickname(String nickname) {
        UserResponseDto user = userService.getUserByNickname(nickname);
        return user.id();
    }

    @Override
    public List<UUID> findTopUserIds(Collection<UUID> excluded, int limit) {
        // "not in ()" is invalid in some dialects, so an impossible id stands in for an empty list
        Collection<UUID> ids = excluded.isEmpty() ? List.of(new UUID(0, 0)) : excluded;
        return userRepository.findTopIds(ids, PageRequest.of(0, limit));
    }

    @Override
    public UserSearchResult searchUsers(String query, int limit) {
        Page<User> page = userRepository.search(query.trim(), PageRequest.of(0, limit));
        return new UserSearchResult(page.map(userMapper::toUserBriefDto).getContent(), page.getTotalElements());
    }
}
