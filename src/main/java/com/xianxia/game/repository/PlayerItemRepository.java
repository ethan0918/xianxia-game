package com.xianxia.game.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.xianxia.game.entity.PlayerItem;

public interface PlayerItemRepository extends JpaRepository<PlayerItem, Long> {

	List<PlayerItem> findByPlayer_Id(Long playerId);
	
}
