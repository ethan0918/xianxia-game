package com.xianxia.game.entity;

import lombok.Data;

@Data
public class Monster {
	
	private String name;
    private int hp;
    private int attack;
    private int defense;
    private int expReward;

}
