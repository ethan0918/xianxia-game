package com.xianxia.game.entity;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "player_stats")
public class PlayerStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 一對一：每個玩家有一組 Stats
    @OneToOne
    @JoinColumn(name = "player_id", unique = true)
    private Player player;

    // 基礎屬性（RPG 通用）
    private int strength = 5;        // 力量：增加物理攻擊
    private int agility = 5;         // 敏捷：增加迴避、速度
    private int intelligence = 5;    // 智力：增加 MP 上限 / 魔攻
    private int vitality = 5;        // 體質：增加 HP 上限

    // 高級屬性
    private double critRate = 0.05;      // 5% 暴擊率
    private double critDamage = 1.5;     // 150% 暴擊傷害
    private double dodgeRate = 0.02;     // 2% 迴避率
    
    // 可分配點數
    private int availablePoints = 10;
    
    @OneToOne
    @JoinColumn(name = "weapon_id")
    private Item weapon;

    @OneToOne
    @JoinColumn(name = "armor_id")
    private Item armor;
    
    @OneToOne
    @JoinColumn(name = "skill_id")
    private Skill skill;
    
}
