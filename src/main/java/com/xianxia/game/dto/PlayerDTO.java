package com.xianxia.game.dto;

import lombok.Data;

@Data
public class PlayerDTO {

	private Long id;
	private String username;
	private int level;
	private int hp;
	private int mp;
	private int attack;
	private int defense;
	private int exp;

}
