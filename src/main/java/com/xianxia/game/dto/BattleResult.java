package com.xianxia.game.dto;

import java.util.List;

import lombok.Data;

@Data
public class BattleResult {

    private boolean playerWin;
    private int playerHp;
    private int monsterHp;
    private int expGained;

    private List<String> logs;  // 每回合戰報，例如 ["玩家攻擊造成 10 傷害", "怪物攻擊造成 3 傷害"]

    private String droppedItem;
}
