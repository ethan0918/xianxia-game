package com.xianxia.game.service.impl;

import org.springframework.stereotype.Service;

import com.xianxia.game.dto.AllocateResponse;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.service.PlayerStatsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlayerStatsServiceImpl implements PlayerStatsService {

	private final PlayerStatsRepository statsRepo;

	@Override
	public PlayerStats createDefaultStats(Player player) {

		System.out.println(">>> createDefaultStats 被呼叫, playerId = " + player.getId());
		// 防止重複建立
		if (statsRepo.findByPlayer_Id(player.getId()) != null) {
			System.out.println(">>> Stats 已存在，直接回傳");
			return statsRepo.findByPlayer_Id(player.getId());
		}

		System.out.println(">>> 建立新的 stats");

		PlayerStats stats = new PlayerStats();
		stats.setPlayer(player); // 綁定玩家

		// 初始數值（也可改為常數或 config）
		stats.setStrength(5);
		stats.setAgility(5);
		stats.setIntelligence(5);
		stats.setVitality(5);

		stats.setCritRate(0.05);
		stats.setCritDamage(1.5);
		stats.setDodgeRate(0.02);

		System.out.println("Saving stats to DB...");
		return statsRepo.save(stats);
	}

	@Override
	public PlayerStats getStats(Long playerId) {
		return statsRepo.findByPlayer_Id(playerId);
	}
	
	@Override
	public AllocateResponse allocateStat(Long playerId, String attribute, int points) {

	    PlayerStats stats = statsRepo.findByPlayer_Id(playerId);
	    AllocateResponse res = new AllocateResponse();

	    if (stats == null) {
	        res.setSuccess(false);
	        res.setMessage("找不到角色屬性資料");
	        return res;
	    }

	    if (points <= 0) {
	        res.setSuccess(false);
	        res.setMessage("加點必須大於 0");
	        return res;
	    }

	    if (stats.getAvailablePoints() < points) {
	        res.setSuccess(false);
	        res.setMessage("可用點數不足");
	        res.setRemainingPoints(stats.getAvailablePoints());
	        return res;
	    }

	    // 扣除可用點數
	    stats.setAvailablePoints(stats.getAvailablePoints() - points);

	    switch (attribute.toLowerCase()) {
	        case "strength" -> stats.setStrength(stats.getStrength() + points);
	        case "agility" -> stats.setAgility(stats.getAgility() + points);
	        case "intelligence" -> stats.setIntelligence(stats.getIntelligence() + points);
	        case "vitality" -> stats.setVitality(stats.getVitality() + points);
	        default -> {
	            res.setSuccess(false);
	            res.setMessage("未知屬性：" + attribute);
	            return res;
	        }
	    }

	    statsRepo.save(stats);

	    // 填入結果
	    res.setSuccess(true);
	    res.setMessage("加點成功");
	    res.setRemainingPoints(stats.getAvailablePoints());

	    res.setStrength(stats.getStrength());
	    res.setAgility(stats.getAgility());
	    res.setIntelligence(stats.getIntelligence());
	    res.setVitality(stats.getVitality());

	    return res;
	}

}
