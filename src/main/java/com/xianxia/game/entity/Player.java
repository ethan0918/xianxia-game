package com.xianxia.game.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "player")
public class Player {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 50)
	private String username;

	@Column(nullable = false)
	private String password;

	private int level = 1;

	private int hp = 100;
	private int mp = 50;

	private int attack = 10;
	private int defense = 5;

	private int exp = 0;

	@Column(name = "create_time")
	private LocalDateTime createTime = LocalDateTime.now();
	
	private int stamina = 10;        // 目前體力
	private int maxStamina = 10;     // 最大體力

}
