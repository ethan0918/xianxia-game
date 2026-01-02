package com.xianxia.game.service.impl;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.xianxia.game.dto.PlayerDTO;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.repository.PlayerRepository;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.security.JwtService;
import com.xianxia.game.service.PlayerService;
import com.xianxia.game.service.PlayerStatsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlayerServiceImpl implements PlayerService {

	private final PlayerRepository playerRepository;
	
	private final JwtService jwtService; // 新增 JWT 服務
	
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	
	private final PlayerStatsService statsService; 

	@Override
	public Player register(String username, String password) {

		// 檢查帳號是否重複
		if (playerRepository.findByUsername(username).isPresent()) {
			throw new RuntimeException("Username already exists.");
		}

		// 建立 Player
		Player player = new Player();
		player.setUsername(username);
		player.setPassword(passwordEncoder.encode(password)); // 密碼加密
		
		Player saved = playerRepository.save(player);

        // ★ 註冊時順便建立預設屬性
        statsService.createDefaultStats(saved);

		return saved;
	}

	@Override
	public Player findByUsername(String username) {
		return playerRepository.findByUsername(username).orElse(null);
	}

	@Override
	public String login(String username, String rawPassword) {

		Player player = playerRepository.findByUsername(username).orElse(null);

        if (player == null) {
            throw new RuntimeException("User not found");
        }

        // 密碼驗證
        if (!passwordEncoder.matches(rawPassword, player.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // 產生 JWT Token
        return jwtService.generateToken(player.getUsername());

	}
	
	@Override
	public PlayerDTO getPlayerProfile(String username) {

	    Player player = playerRepository.findByUsername(username)
	            .orElseThrow(() -> new RuntimeException("Player not found"));

	    PlayerDTO dto = new PlayerDTO();
	    dto.setId(player.getId());
	    dto.setUsername(player.getUsername());
	    dto.setLevel(player.getLevel());
	    dto.setHp(player.getHp());
	    dto.setMp(player.getMp());
	    dto.setAttack(player.getAttack());
	    dto.setDefense(player.getDefense());
	    dto.setExp(player.getExp());

	    return dto;
	}
	
	@Override
    public PlayerStats getStats(Long playerId) {
        return statsService.getStats(playerId);  // ★ 不再直接 repo
    }
	
}
