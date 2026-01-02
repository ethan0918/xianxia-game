package com.xianxia.game.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.xianxia.game.entity.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {

	Optional<Player> findByUsername(String username);
	
}
