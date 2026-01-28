package com.xianxia.game.service;

import com.xianxia.game.dto.AllocateResponse;
import com.xianxia.game.dto.EquipResponse;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;

public interface PlayerStatsService {

	PlayerStats createDefaultStats(Player player);

	PlayerStats getStats(Long playerId);
	
	AllocateResponse allocateStat(Long playerId, String attribute, int points);
	
	EquipResponse equipItem(Long playerId, Long itemId);

}
