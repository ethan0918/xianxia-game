package com.xianxia.game.entity;

import com.xianxia.game.entity.enums.SkillType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;          // 技能名稱
    private double damageRate;    // 傷害倍率，例如 1.5
    private double triggerRate;   // 觸發機率，例如 0.2 = 20%
    
    private double hitBonus;     // 命中加成，例如 +0.1
    private double dodgeBonus;   // 閃避加成，例如 +0.05
    
    @Enumerated(EnumType.STRING)
    private SkillType type;   // 技能類型
    
    private int cooldown;   // 冷卻回合數
    
}

