package com.xianxia.game.entity;

import com.xianxia.game.entity.enums.ItemType;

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
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;      // 道具名稱
    
    @Enumerated(EnumType.STRING)
    private ItemType type;      // 道具類型：weapon / armor / potion ...
    
    private String rarity;    // 普通 / 稀有 / 史詩 / 傳說
    
    private String description; // 道具描述
    private int price;          // 價格（商店/掉落估值）
    private String icon;        // 前端用的 icon key（可選）

    // 裝備屬性加成
    private int attackBonus;
    private int defenseBonus;
    private int strengthBonus;
    private int agilityBonus;
    private int intelligenceBonus;
    private int vitalityBonus;

}
