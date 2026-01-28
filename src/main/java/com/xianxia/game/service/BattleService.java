package com.xianxia.game.service;

import com.xianxia.game.dto.BattleResult;

public interface BattleService {
	
	BattleResult fight(Long playerId);

}
