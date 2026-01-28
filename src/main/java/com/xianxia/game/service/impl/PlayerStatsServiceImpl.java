package com.xianxia.game.service.impl;

import org.springframework.stereotype.Service;

import com.xianxia.game.dto.AllocateResponse;
import com.xianxia.game.dto.EquipResponse;
import com.xianxia.game.entity.Item;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.repository.InventoryRepository;
import com.xianxia.game.repository.ItemRepository;
import com.xianxia.game.repository.PlayerRepository;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.service.PlayerStatsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlayerStatsServiceImpl implements PlayerStatsService {

	private final PlayerStatsRepository statsRepo;
	private final PlayerRepository playerRepo;
	private final ItemRepository itemRepo;
	private final InventoryRepository inventoryRepo;
	
	private static final int BASE_ATK = 10;
	private static final int BASE_DEF = 5;
	private static final int BASE_HP  = 100;
	private static final int BASE_MP  = 50;

	private static final double BASE_CRIT_RATE   = 0.05;
	private static final double BASE_DODGE_RATE  = 0.02;
	private static final double BASE_CRIT_DAMAGE = 1.5;

	@Override
	public PlayerStats createDefaultStats(Player player) {

		System.out.println(">>> createDefaultStats 被呼叫, playerId = " + player.getId());
		// 防止重複建立
		if (statsRepo.findByPlayer_Id(player.getId()) != null) {
			System.out.println(">>> Stats 已存在，直接回傳");
			return statsRepo.findByPlayer_Id(player.getId());
		}

		System.out.println(">>> 建立新的 stats");

		PlayerStats stats = new PlayerStats();
		stats.setPlayer(player); // 綁定玩家

		// 初始數值（也可改為常數或 config）
		stats.setStrength(5);
		stats.setAgility(5);
		stats.setIntelligence(5);
		stats.setVitality(5);

		stats.setCritRate(0.05);
		stats.setCritDamage(1.5);
		stats.setDodgeRate(0.02);
		
		stats.setAvailablePoints(10); // 初始可用點數

		System.out.println("Saving stats to DB...");
		return statsRepo.save(stats);
	}

	@Override
	public PlayerStats getStats(Long playerId) {
		return statsRepo.findByPlayer_Id(playerId);
	}
	
	@Override
	public AllocateResponse allocateStat(Long playerId, String attribute, int points) {

	    PlayerStats stats = statsRepo.findByPlayer_Id(playerId);
	    AllocateResponse res = new AllocateResponse();

	    if (stats == null) {
	        res.setSuccess(false);
	        res.setMessage("找不到角色屬性資料");
	        return res;
	    }

	    if (points <= 0) {
	        res.setSuccess(false);
	        res.setMessage("加點必須大於 0");
	        return res;
	    }

	    if (stats.getAvailablePoints() < points) {
	        res.setSuccess(false);
	        res.setMessage("可用點數不足");
	        res.setRemainingPoints(stats.getAvailablePoints());
	        return res;
	    }
	    
	    // 找到 Player
	    Player player = stats.getPlayer();

	    // 扣除可用點數
	    stats.setAvailablePoints(stats.getAvailablePoints() - points);

	    switch (attribute.toLowerCase()) {
	        case "strength" -> stats.setStrength(stats.getStrength() + points);
	        case "agility" -> stats.setAgility(stats.getAgility() + points);
	        case "intelligence" -> stats.setIntelligence(stats.getIntelligence() + points);
	        case "vitality" -> stats.setVitality(stats.getVitality() + points);
	        default -> {
	            res.setSuccess(false);
	            res.setMessage("未知屬性：" + attribute);
	            return res;
	        }
	    }
	    
	    // 重新計算戰鬥數值
	    recalcCombatStats(player, stats);

	    // 儲存 player + stats
	    playerRepo.save(player);
	    statsRepo.save(stats);

	    // 填入結果
	    res.setSuccess(true);
	    res.setMessage("加點成功");
	    res.setRemainingPoints(stats.getAvailablePoints());

	    res.setStrength(stats.getStrength());
	    res.setAgility(stats.getAgility());
	    res.setIntelligence(stats.getIntelligence());
	    res.setVitality(stats.getVitality());
	    
	    res.setAttack(player.getAttack());
	    res.setDefense(player.getDefense());
	    res.setHp(player.getHp());
	    res.setMp(player.getMp());

	    res.setCritRate(stats.getCritRate());
	    res.setCritDamage(stats.getCritDamage());
	    res.setDodgeRate(stats.getDodgeRate());
	    
	    return res;
	}
	
	private void recalcCombatStats(Player player, PlayerStats stats) {

	    // 1) 先拿「基礎屬性」
	    int totalStr = stats.getStrength();
	    int totalAgi = stats.getAgility();
	    int totalInt = stats.getIntelligence();
	    int totalVit = stats.getVitality();

	    int bonusAtk = 0;
	    int bonusDef = 0;

	    // 2) 裝備加總（抽成方法，避免重複）
	    Item weapon = stats.getWeapon();
	    if (weapon != null) {
	        Bonus b = toBonus(weapon);
	        totalStr += b.str; totalAgi += b.agi; totalInt += b.intel; totalVit += b.vit;
	        bonusAtk += b.atk; bonusDef += b.def;
	    }

	    Item armor = stats.getArmor();
	    if (armor != null) {
	        Bonus b = toBonus(armor);
	        totalStr += b.str; totalAgi += b.agi; totalInt += b.intel; totalVit += b.vit;
	        bonusAtk += b.atk; bonusDef += b.def;
	    }

	    // 3) 套你的公式（裝備 atk/def 額外加上去）
	    int finalAtk = BASE_ATK + totalStr * 2 + bonusAtk;
	    int finalDef = BASE_DEF + totalVit * 2 + bonusDef;
	    int finalHp  = BASE_HP + totalVit * 10;
	    int finalMp  = BASE_MP + totalInt * 5;

	    player.setAttack(finalAtk);
	    player.setDefense(finalDef);
	    player.setHp(finalHp);
	    player.setMp(finalMp);

	    // 4) Crit / Dodge：建議做 clamp，避免變成 > 1
	    double critRate   = BASE_CRIT_RATE + totalAgi * 0.005;
	    double dodgeRate  = BASE_DODGE_RATE + totalAgi * 0.003;
	    double critDamage = BASE_CRIT_DAMAGE + totalStr * 0.01;

	    stats.setCritRate(clamp01(critRate));
	    stats.setDodgeRate(clamp01(dodgeRate));
	    stats.setCritDamage(critDamage);
	}

	private static double clamp01(double v) {
	    return Math.max(0.0, Math.min(1.0, v));
	}

	private static Bonus toBonus(Item item) {
	    Bonus b = new Bonus();
	    b.atk = item.getAttackBonus();
	    b.def = item.getDefenseBonus();
	    b.str = item.getStrengthBonus();
	    b.agi = item.getAgilityBonus();
	    b.intel = item.getIntelligenceBonus();
	    b.vit = item.getVitalityBonus();
	    return b;
	}

	private static class Bonus {
	    int atk, def, str, agi, intel, vit;
	}
	
	@Override
	public EquipResponse equipItem(Long playerId, Long itemId) {

	    PlayerStats stats = statsRepo.findByPlayer_Id(playerId);
	    Player player = playerRepo.findById(playerId).orElseThrow();
	    Item item = itemRepo.findById(itemId).orElseThrow();

	    EquipResponse res = new EquipResponse();

	    // 確認 item 是否在玩家背包裡
	    boolean owned = inventoryRepo.findByPlayer_Id(playerId)
	                    .stream().anyMatch(inv -> inv.getItem().getId().equals(itemId));

	    if (!owned) {
	        res.setSuccess(false);
	        res.setMessage("你沒有這件物品");
	        return res;
	    }

	    switch (item.getType()) {

	        case WEAPON -> stats.setWeapon(item);
	        case ARMOR -> stats.setArmor(item);
	        default -> {
	            res.setSuccess(false);
	            res.setMessage("此道具不能裝備");
	            return res;
	        }
	    }

	    // 重新計算戰鬥力
	    recalcCombatStats(player, stats);

	    statsRepo.save(stats);
	    playerRepo.save(player);

	    res.setSuccess(true);
	    res.setMessage("裝備成功");
	    res.setAttack(player.getAttack());
	    res.setDefense(player.getDefense());
	    res.setHp(player.getHp());
	    res.setMp(player.getMp());

	    res.setWeaponName(
	        stats.getWeapon() != null ? stats.getWeapon().getName() : null
	    );
	    res.setArmorName(
	        stats.getArmor() != null ? stats.getArmor().getName() : null
	    );
	    return res;
	}


}
