package com.xianxia.game.service;

import com.xianxia.game.entity.PlayerStats;

public interface LevelUpService {
	
	PlayerStats gainExp(Long playerId, int gainedExp);

}
