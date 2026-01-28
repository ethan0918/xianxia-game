package com.xianxia.game.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xianxia.game.dto.CombatResponse;
import com.xianxia.game.entity.Player;
import com.xianxia.game.service.CombatService;
import com.xianxia.game.service.PlayerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CombatController {
	
	private final PlayerService playerService;
    private final CombatService combatService;

    @PostMapping("/combat/attack")
    public CombatResponse attack(@RequestParam Long targetId) {

        String username = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        Player attacker = playerService.findByUsername(username);

        return combatService.attack(attacker.getId(), targetId);
    }

}
