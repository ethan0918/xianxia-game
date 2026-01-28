package com.xianxia.game.repository;

import java.util.List;

import com.xianxia.game.entity.PlayerInventory;

public interface InventoryRepository {
	
	List<PlayerInventory> findByPlayer_Id(Long playerId);

}
