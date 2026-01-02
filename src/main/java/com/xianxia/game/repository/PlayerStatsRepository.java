package com.xianxia.game.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.xianxia.game.entity.PlayerStats;

public interface PlayerStatsRepository extends JpaRepository<PlayerStats, Long> {
	
	PlayerStats findByPlayer_Id(Long playerId);

}
