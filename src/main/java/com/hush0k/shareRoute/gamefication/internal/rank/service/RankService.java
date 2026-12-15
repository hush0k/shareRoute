package com.hush0k.shareRoute.gamefication.internal.rank.service;

import java.util.UUID;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.gamefication.internal.rank.domain.Rank;
import com.hush0k.shareRoute.gamefication.internal.rank.dto.request.RankCreateDto;
import com.hush0k.shareRoute.gamefication.internal.rank.dto.request.RankTranslationCreateDto;
import com.hush0k.shareRoute.gamefication.internal.rank.dto.request.RankUpdateDto;
import com.hush0k.shareRoute.gamefication.internal.rank.dto.response.RankResponseDto;
import com.hush0k.shareRoute.gamefication.internal.rank.exceptions.RankNotFoundException;
import com.hush0k.shareRoute.gamefication.internal.rank.mapper.RankMapper;
import com.hush0k.shareRoute.gamefication.internal.rank.repository.RankRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class RankService {

    private final RankRepository rankRepository;
    private final RankTranslationService rankTranslationService;
    private final RankMapper rankMapper;

    private static final String DEFAULT_LANGUAGE = "en";

    public RankResponseDto createRank(RankCreateDto dto) {
        Rank rank = rankMapper.toRank(dto);
        Rank created = rankRepository.save(rank);

        RankTranslationCreateDto newTrnaslation = RankTranslationCreateDto.builder()
                .name(dto.name())
                .description(dto.description())
                .languageCode(DEFAULT_LANGUAGE)
                .rank(created)
                .build();

        rankTranslationService.createRankTranslation(newTrnaslation);
        return rankMapper.toResponseDto(created);
    }

    public RankResponseDto updateRank(RankUpdateDto dto, UUID rankId) {
        Rank rank = getRank(rankId);
        rankMapper.updateRank(dto, rank);
        return rankMapper.toResponseDto(rankRepository.save(rank));
    }

    public void deleteRank(UUID rankId) {
        rankRepository.deleteById(rankId);
    }

    public RankResponseDto getRankById(UUID rankId) {
        Rank rank = getRank(rankId);
        return rankMapper.toResponseDto(rank);
    }

    public PageResponse<RankResponseDto> getRanks(Pageable pageable) {
        Page<Rank> page = rankRepository.findAll(pageable);
        Page<RankResponseDto> mapped = page.map(rankMapper::toResponseDto);
        return PageResponse.of(mapped);
    }

    private Rank getRank(UUID rankId) {
        return rankRepository.findById(rankId).orElseThrow(
                () -> {
                    log.warn("Could not find rank with id {}", rankId);
                    return new RankNotFoundException(rankId);
                }
        );
    }

}
