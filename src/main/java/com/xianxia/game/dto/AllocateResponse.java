package com.xianxia.game.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AllocateResponse {

	private boolean success;       // 加點是否成功
    private String message;        // 訊息（如：加點成功 / 點數不足）
    private int remainingPoints;   // 剩餘點數

    // 更新後屬性
    private int strength;
    private int agility;
    private int intelligence;
    private int vitality;
	
    // 更新後戰鬥屬性
    private int attack;
    private int defense;
    private int hp;
    private int mp;

    private double critRate;
    private double critDamage;
    private double dodgeRate;
}
