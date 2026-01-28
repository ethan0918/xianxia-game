package com.xianxia.game.util;

import com.xianxia.game.entity.Item;
import com.xianxia.game.entity.Monster;
import com.xianxia.game.entity.enums.ItemType;

public class MonsterFactory {

	public static Monster createSlime() {
        Monster m = new Monster();
        m.setName("Slime");
        m.setHp(50);
        m.setAttack(5);
        m.setDefense(1);
        m.setExpReward(15);
        return m;
    }

    public static Monster randomMonster() {
        return createSlime(); // 之後可擴充
    }
    
    public static Item dropItem() {

        Item item = new Item();

        // 50% 掉落藥水，30% 武器，20% 防具
        double r = Math.random();

        if (r < 0.5) {
            item.setName("小型治療藥水");
            item.setType(ItemType.POTION);
            item.setRarity("common");
        }
        else if (r < 0.8) {
            item.setName("粗糙木劍");
            item.setType(ItemType.WEAPON);
            item.setRarity("common");
            item.setAttackBonus(2);
        }
        else {
            item.setName("破舊皮甲");
            item.setType(ItemType.ARMOR);
            item.setRarity("common");
            item.setDefenseBonus(1);
        }

        return item;
    }
	
}
