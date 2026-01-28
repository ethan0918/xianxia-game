package com.xianxia.game.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdventureResult {
	
    private String event;          // NOTHING / MONSTER / REWARD
    private String message;
    private BattleResult battle;   // 只有 MONSTER 才有
    private String reward;         // 簡化用（之後可換成物件）

    private boolean success;        // 是否成功進行冒險
    private int remainingStamina;  // 剩餘體力
}
