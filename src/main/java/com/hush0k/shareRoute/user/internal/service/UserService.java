package com.hush0k.shareRoute.user.internal.service;

import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.media.StoredImage;
import com.hush0k.shareRoute.user.internal.UserMapper;
import com.hush0k.shareRoute.user.internal.domain.User;
import com.hush0k.shareRoute.user.internal.dto.request.UserBootstrapDto;
import com.hush0k.shareRoute.user.internal.dto.request.UserCreateDto;
import com.hush0k.shareRoute.user.internal.dto.request.UserUpdateDto;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.user.internal.dto.response.UserResponseDto;
import com.hush0k.shareRoute.user.internal.exception.UserNotFoundByEmail;
import com.hush0k.shareRoute.user.internal.exception.UserNotFoundByNicknameException;
import com.hush0k.shareRoute.user.internal.exception.UserNotFoundException;
import com.hush0k.shareRoute.user.internal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ImageStorage imageStorage;

    @Transactional(readOnly = true)
    public PageResponse<UserResponseDto> getUsers(Pageable pageable){
        Page<User> users = userRepository.findAll(pageable);
        Page<UserResponseDto> mapped = users.map(userMapper::toUserResponseDto);
        return PageResponse.of(mapped);
    }

    @Transactional(readOnly = true)
    public User getUserById(UUID id){
        return userRepository.findById(id).orElseThrow(
                () -> {
                   log.warn("User with id {} not found", id);
                    return new UserNotFoundException(id);
                }
        );
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserByEmail(String email){
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> {
                    log.warn("User with email {} not found", email);
                    return new UserNotFoundByEmail(email);
                }
        );
        return userMapper.toUserResponseDto(user);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByEmailWithoutException(String email){
        User user = userRepository.findByEmail(email).orElse(null);
        return Optional.ofNullable(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserByNickname(String nickname){
        User user = userRepository.findByNickname(nickname).orElseThrow(
                () -> {
                    log.warn("User with name {} not found", nickname);
                    return new UserNotFoundByNicknameException(nickname);
                }
        );
        return userMapper.toUserResponseDto(user);
    }

    @Transactional(readOnly = true)
    public boolean isNicknameTaken(String nickname){
        return userRepository.existsByNickname(nickname);
    }

    public UserResponseDto createUser(UserCreateDto dto){
        User user = userMapper.toUser(dto);
        User createdUser = userRepository.save(user);

        return userMapper.toUserResponseDto(createdUser);
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void createBootstrapUser(UserBootstrapDto dto) {
        log.info("createBootstrapUser: id={}, email={}, nickname={}, firstName={}, lastName={}",
                dto.id(), dto.email(), dto.nickname(), dto.firstName(), dto.lastName());

        User user = new User();
        user.setId(dto.id());
        user.setEmail(dto.email());
        user.setNickname(dto.nickname());
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setLanguage(dto.languageCode());
        user.setDateOfBirth(dto.dateOfBirth());
        user.setDescription(dto.description());
        user.setCountryId(dto.countryId());
        user.setCityId(dto.cityId());
        user.setCompleteRegistration(false);
        user.setFirstEnter(true);

        User createdUser = userRepository.saveAndFlush(user);
        log.info("createBootstrapUser: saved & flushed id={}", createdUser.getId());
        userMapper.toUserResponseDto(createdUser);
    }

    public UserResponseDto updateUser(UUID id, UserUpdateDto dto){
        User user = getUserById(id);
        userMapper.updateUserFromDto(dto, user);
        User updatedUser = userRepository.save(user);

        return userMapper.toUserResponseDto(updatedUser);
    }

    public void deleteUser(UUID id){
        User user = getUserById(id);
        String avatar = user.getAvatar();
        userRepository.delete(user);
        if (avatar != null) {
            imageStorage.deleteAfterCommit(List.of(avatar));
        }
    }

    /** Заменяет аватарку: сжимает (full 512 px / thumb 128 px), старую удаляет из хранилища. */
    public UserResponseDto updateAvatar(UUID userId, MultipartFile file) {
        User user = getUserById(userId);
        String old = user.getAvatar();
        StoredImage stored = imageStorage.upload(file, ImageFolder.AVATARS, userId);
        user.setAvatar(stored.fullUrl());
        User saved = userRepository.save(user);
        if (old != null) {
            imageStorage.deleteAfterCommit(List.of(old));
        }
        return userMapper.toUserResponseDto(saved);
    }

    public UserResponseDto deleteAvatar(UUID userId) {
        User user = getUserById(userId);
        String old = user.getAvatar();
        user.setAvatar(null);
        User saved = userRepository.save(user);
        if (old != null) {
            imageStorage.deleteAfterCommit(List.of(old));
        }
        return userMapper.toUserResponseDto(saved);
    }

}
