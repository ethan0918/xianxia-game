package com.xianxia.game.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xianxia.game.dto.BattleResult;
import com.xianxia.game.entity.Player;
import com.xianxia.game.service.BattleService;
import com.xianxia.game.service.PlayerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/battle")
@RequiredArgsConstructor
public class BattleController {

    private final PlayerService playerService;
    private final BattleService battleService;

    @PostMapping("/fight")
    public BattleResult fight() {

        String username = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        Player player = playerService.findByUsername(username);

        return battleService.fight(player.getId());
    }

}
