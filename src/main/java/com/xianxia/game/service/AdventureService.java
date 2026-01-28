package com.xianxia.game.service;

import com.xianxia.game.dto.AdventureResult;
import com.xianxia.game.entity.enums.RegionType;

public interface AdventureService {
	AdventureResult explore(Long playerId, RegionType region);
}
