package com.blackjack.blackjackgame.ranking.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.repository.PlayerRankingRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class MySqlRankingRepositoryAdapter implements PlayerRankingRepository {
    private final SpringDataRankingRepository springDataRankingRepository;
    private final RankingPersistenceMapper rankingPersistenceMapper;

    public MySqlRankingRepositoryAdapter(
            SpringDataRankingRepository springDataRankingRepository,
            RankingPersistenceMapper rankingPersistenceMapper) {
        Objects.requireNonNull(springDataRankingRepository, "Spring Data ranking repository cannot be null");
        Objects.requireNonNull(rankingPersistenceMapper, "Ranking persistence mapper cannot be null");

        this.springDataRankingRepository = springDataRankingRepository;
        this.rankingPersistenceMapper = rankingPersistenceMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PlayerRanking> findByPlayerName(String playerName) {
        Objects.requireNonNull(playerName, "Player name cannot be null");

        return springDataRankingRepository.findByPlayerName(playerName)
                .map(rankingPersistenceMapper::toDomain);
    }

    @Override
    @Transactional
    @CacheEvict(value = "ranking", allEntries = true)
    public void save(PlayerRanking playerRanking) {
        Objects.requireNonNull(playerRanking, "Player ranking cannot be null");

        springDataRankingRepository.findByPlayerName(playerRanking.playerName())
                .ifPresentOrElse(
                        existingEntity -> {
                            existingEntity.updateStats(
                                    playerRanking.gamesPlayed(),
                                    playerRanking.wins(),
                                    playerRanking.losses(),
                                    playerRanking.draws());
                            springDataRankingRepository.save(existingEntity);
                        },
                        () -> springDataRankingRepository.save(rankingPersistenceMapper.toNewEntity(playerRanking)));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("ranking")
    public List<PlayerRanking> findAllOrderedByWins() {
        return springDataRankingRepository.findAllByOrderByWinsDescGamesPlayedAsc().stream()
                .map(rankingPersistenceMapper::toDomain)
                .toList();
    }
}
