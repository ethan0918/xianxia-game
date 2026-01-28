package com.xianxia.game.util;

public class LevelTable {
	
	// 取得某等級升級所需 EXP
    public static int expRequiredForLevel(int level) {
        return (int) Math.pow(level * 10, 1.5);
    }

}
