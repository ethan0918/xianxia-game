package com.xianxia.game.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xianxia.game.dto.AdventureResult;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.enums.RegionType;
import com.xianxia.game.service.AdventureService;
import com.xianxia.game.service.PlayerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/adventure")
@RequiredArgsConstructor
public class AdventureController {

    private final AdventureService adventureService;
    private final PlayerService playerService;

    @PostMapping("/explore")
    public AdventureResult explore(@RequestParam RegionType region) {

        String username = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        Player player = playerService.findByUsername(username);

        return adventureService.explore(player.getId(), region);
    }

}
