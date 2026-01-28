package com.xianxia.game.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "player_items")
public class PlayerItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 物品資訊
    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    // 玩家
    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    private int quantity = 1;     // 數量
	
}
