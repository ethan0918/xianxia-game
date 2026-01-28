package com.xianxia.game.service.impl;

import org.springframework.stereotype.Service;

import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.repository.PlayerRepository;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.service.LevelUpService;
import com.xianxia.game.util.LevelTable;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LevelUpServiceImpl implements LevelUpService {

    private final PlayerRepository playerRepo;
    private final PlayerStatsRepository statsRepo;

    @Override
    public PlayerStats gainExp(Long playerId, int gainedExp) {

        Player player = playerRepo.findById(playerId).orElseThrow();
        PlayerStats stats = statsRepo.findByPlayer_Id(playerId);

        // 增加 EXP
        player.setExp(player.getExp() + gainedExp);

        // 升級檢查（可能一次升好幾級）
        while (player.getExp() >= LevelTable.expRequiredForLevel(player.getLevel())) {

            int required = LevelTable.expRequiredForLevel(player.getLevel());
            player.setExp(player.getExp() - required);
            player.setLevel(player.getLevel() + 1);

            // 升級獎勵
            stats.setAvailablePoints(stats.getAvailablePoints() + 5);

            // 基礎屬性自然成長（可調整）
            stats.setVitality(stats.getVitality() + 1);
            stats.setIntelligence(stats.getIntelligence() + 1);
        }

        playerRepo.save(player);
        statsRepo.save(stats);

        return stats;
    }

}
