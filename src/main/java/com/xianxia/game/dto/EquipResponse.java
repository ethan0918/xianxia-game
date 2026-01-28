package com.xianxia.game.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipResponse {
	
	private boolean success;
    private String message;
    
    // 戰鬥屬性（來自 Player）
    private int attack;
    private int defense;
    private int hp;
    private int mp;

    // 裝備狀態
    private String weaponName;
    private String armorName;

}
