package com.xianxia.game.service;

import com.xianxia.game.dto.CombatResponse;

public interface CombatService {
	
	CombatResponse attack(Long attackerId, Long targetId);

}
