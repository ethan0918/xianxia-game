package com.xianxia.game.controller;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerItem;
import com.xianxia.game.repository.PlayerItemRepository;
import com.xianxia.game.service.PlayerService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final PlayerService playerService;
    private final PlayerItemRepository playerItemRepo;

    @GetMapping("/my")
    public List<PlayerItem> myItems() {

        String username = (String) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        Player player = playerService.findByUsername(username);

        return playerItemRepo.findByPlayer_Id(player.getId());
    }

}
