package com.xianxia.game.service.impl;

import org.springframework.stereotype.Service;

import com.xianxia.game.dto.AdventureResult;
import com.xianxia.game.dto.BattleResult;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.entity.enums.RegionType;
import com.xianxia.game.repository.PlayerRepository;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.service.AdventureService;
import com.xianxia.game.service.BattleService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdventureServiceImpl implements AdventureService {

    private final BattleService battleService;
    private final PlayerRepository playerRepo;
    private final PlayerStatsRepository statsRepo;

    @Override
    public AdventureResult explore(Long playerId, RegionType region) {
    	
    	Player player = playerRepo.findById(playerId).orElseThrow();
    	PlayerStats stats = statsRepo.findByPlayer_Id(playerId);

    	// 體力檢查
        if (player.getStamina() <= 0) {
            AdventureResult res = new AdventureResult();
            res.setSuccess(false);
            res.setMessage("體力不足，無法冒險");
            res.setRemainingStamina(player.getStamina());
            return res;
        }
        
        // 消耗體力
        player.setStamina(player.getStamina() - 1);
        playerRepo.save(player);
    	
    	double encounterRate = calculateEncounterRate(player, stats, region);
        double roll = Math.random(); // 0.0 ~ 1.0
        
        AdventureResult res = new AdventureResult();

        if (roll < encounterRate) {
            // 遇怪
            BattleResult battle = battleService.fight(playerId);
            res.setEvent("MONSTER");
            res.setMessage("你遇到了一隻怪物！");
            res.setBattle(battle);

        } else if (roll < 0.85) {
            // 25% 無事
            res.setEvent("NOTHING");
            res.setMessage("這一段旅程風平浪靜。");

        } else {
            // 15% 獎勵（先簡化）
            res.setEvent("REWARD");
            res.setMessage("你撿到了一些補給品！");
            res.setReward("簡易補給包");
        }

        res.setSuccess(true);
        res.setRemainingStamina(player.getStamina());
        return res;
    }
    
    private double calculateEncounterRate(Player player, PlayerStats stats, RegionType region) {

    	double baseRate = region.getBaseEncounterRate();

        double levelBonus = player.getLevel() * 0.01;
        double agilityReduction = stats.getAgility() * 0.005;

        double finalRate = baseRate + levelBonus - agilityReduction;

        return Math.min(Math.max(finalRate, 0.2), 0.95);
    }

}
