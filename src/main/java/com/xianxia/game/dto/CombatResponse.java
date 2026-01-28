package com.xianxia.game.dto;

import lombok.Data;

@Data
public class CombatResponse {

	private int damage;
    private boolean crit; // 暴擊
    private boolean dodge; // 閃避

    private int attackerHp;
    private int targetHp;

    private String message;
	
}
