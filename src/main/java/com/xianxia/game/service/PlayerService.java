package com.xianxia.game.service;

import com.xianxia.game.dto.PlayerDTO;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;

public interface PlayerService {
	
	Player register(String username, String password);

    Player findByUsername(String username);
    
    String login(String username, String password);
    
    PlayerDTO getPlayerProfile(String username);
    
    PlayerStats getStats(Long playerId);
    
}
