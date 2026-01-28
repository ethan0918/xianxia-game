package com.xianxia.game.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xianxia.game.config.JwtTokenProvider;
import com.xianxia.game.dto.AllocateResponse;
import com.xianxia.game.dto.EquipResponse;
import com.xianxia.game.dto.PlayerDTO;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.service.LevelUpService;
import com.xianxia.game.service.PlayerService;
import com.xianxia.game.service.PlayerStatsService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/player")
@RequiredArgsConstructor
public class PlayerController {

	private final PlayerService playerService;
	
	private final JwtTokenProvider jwtTokenProvider;
	
	private final PlayerStatsService playerStatsService;
	
	private final LevelUpService levelUpService;

	// 註冊玩家
	@PostMapping("/register")
	public Player register(@RequestParam String username, @RequestParam String password) {
		return playerService.register(username, password);
	}

	// 查詢玩家
	@GetMapping("/{username}")
	public Player findByUsername(@PathVariable String username) {
		return playerService.findByUsername(username);
	}
	
	@PostMapping("/login")
	public Map<String, Object> login(@RequestParam String username, @RequestParam String password) {

		// 產生 JWT
		String token = playerService.login(username, password);

		Map<String, Object> result = new HashMap<>();
		result.put("token", token);
		result.put("username", username);

		return result;
	}
	
	@GetMapping("/profile")
	public String profile() {
	    return "OK, you accessed protected resource!";
	}
	
	@GetMapping("/me")
	public PlayerDTO getMyProfile() {

	    // 從 SecurityContextHolder 取得登入的玩家名稱
	    String username = (String) SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getPrincipal();

	    return playerService.getPlayerProfile(username);
	}

	@GetMapping("/me/stats")
	public PlayerStats myStats() {
	    String username = (String) SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getPrincipal();

	    Player player = playerService.findByUsername(username);

	    return playerStatsService.getStats(player.getId());
	}
	
	@PostMapping("/stats/allocate")
	public AllocateResponse allocate(
	        @RequestParam String attribute,
	        @RequestParam int points) {

	    String username = (String) SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getPrincipal();

	    Player player = playerService.findByUsername(username);

	    return playerStatsService.allocateStat(player.getId(), attribute, points);
	}
	
	@PostMapping("/exp/gain")
	public PlayerStats gainExp(@RequestParam int amount) {

	    String username = (String) SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getPrincipal();

	    Player player = playerService.findByUsername(username);

	    return levelUpService.gainExp(player.getId(), amount);
	}
	
	@PostMapping("/me/equip")
	public EquipResponse equip(
	        @RequestParam Long itemId,
	        @RequestParam String slot // weapon / armor
	){
	    String username = (String) SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getPrincipal();

	    Player player = playerService.findByUsername(username);

	    return playerStatsService.equipItem(player.getId(), itemId);
	}
	
}