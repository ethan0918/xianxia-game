package com.xianxia.game.entity.enums;

public enum RegionType {
	
	PLAINS(0.6),     // 平原：正常
    FOREST(0.7),     // 森林：高遇怪
    CAVE(0.8),       // 洞穴：很高
    TOWN(0.1);       // 城鎮：幾乎不遇怪

    private final double baseEncounterRate;

    RegionType(double rate) {
        this.baseEncounterRate = rate;
    }

    public double getBaseEncounterRate() {
        return baseEncounterRate;
    }

}
