package com.xianxia.game.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.xianxia.game.dto.BattleResult;
import com.xianxia.game.entity.Item;
import com.xianxia.game.entity.Monster;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerItem;
import com.xianxia.game.entity.PlayerSkill;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.entity.Skill;
import com.xianxia.game.entity.enums.SkillType;
import com.xianxia.game.repository.ItemRepository;
import com.xianxia.game.repository.PlayerItemRepository;
import com.xianxia.game.repository.PlayerRepository;
import com.xianxia.game.repository.PlayerSkillRepository;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.service.BattleService;
import com.xianxia.game.service.LevelUpService;
import com.xianxia.game.util.MonsterFactory;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BattleServiceImpl implements BattleService {

    private final PlayerRepository playerRepo;
    private final PlayerStatsRepository statsRepo;
    private final LevelUpService levelUpService;
    private final ItemRepository itemRepo;
    private final PlayerItemRepository playerItemRepo;
    private final PlayerSkillRepository playerSkillRepo;

    @Override
    public BattleResult fight(Long playerId) {

        Player player = playerRepo.findById(playerId).orElseThrow();
        PlayerStats stats = statsRepo.findByPlayer_Id(playerId);

        Monster monster = MonsterFactory.randomMonster();

        int playerHp = player.getHp();
        int monsterHp = monster.getHp();

        List<String> logs = new ArrayList<>();

        while (playerHp > 0 && monsterHp > 0) {

        	if (useSkillIfAvailable(player, monster, logs)) {
        	    // 技能已出手，什麼都不用做
        	} else {
        		// 沒技能 or 冷卻中 → 普攻
        		// 玩家攻擊（含暴擊）
        		if (isHit(stats, logs)) {
        			int base = calculatePlayerDamage(player, stats, logs);
        			int rawDamage = applySkillIfTriggered(base, logs);
        			int dmg = Math.max(1, rawDamage - monster.getDefense());
        			monsterHp -= dmg;
        			logs.add("玩家攻擊造成 " + dmg + " 傷害");
        		} else {
        			logs.add("玩家的攻擊落空");
        		}
        	}

            if (monsterHp <= 0) break;

            // 怪物反擊（含閃避）
            if (!isDodged(stats, logs)) {
                int mdmg = Math.max(1, monster.getAttack() - player.getDefense());
                playerHp -= mdmg;
                logs.add(monster.getName() + " 攻擊造成 " + mdmg + " 傷害");
            }
            
            decreaseSkillCooldown(player.getId());
        }

        BattleResult result = new BattleResult();
        result.setPlayerHp(Math.max(playerHp, 0));
        result.setMonsterHp(Math.max(monsterHp, 0));
        result.setLogs(logs);

        if (playerHp > 0) {
            result.setPlayerWin(true);

            // 勝利 → 給 EXP
            result.setExpGained(monster.getExpReward());
            levelUpService.gainExp(playerId, monster.getExpReward());
            
            // 掉落物加入
            Item drop = MonsterFactory.dropItem();
            itemRepo.save(drop);  // 先存物品（如果之後物品有固定表，就不用存）

            PlayerItem pi = new PlayerItem();
            pi.setItem(drop);
            pi.setPlayer(player);
            pi.setQuantity(1);

            playerItemRepo.save(pi);

            result.setDroppedItem(drop.getName());
            
        } else {
            result.setPlayerWin(false);
            result.setExpGained(0);
        }

        return result;
    }
    
    private int calculatePlayerDamage(Player player, PlayerStats stats, List<String> logs) {

        int baseDamage = Math.max(player.getAttack() - 5, 1);

        //暴擊判定
        boolean isCrit = Math.random() < stats.getCritRate();
        double critMultiplier = isCrit ? stats.getCritDamage() : 1.0;
        
        if (isCrit) {
            logs.add("暴擊觸發！");
        }
        
        // 技能倍率
        double skillMultiplier = 1.0;

        if (stats.getSkill() != null) {
            Skill skill = stats.getSkill();

            if (Math.random() < skill.getTriggerRate()) {
                skillMultiplier = skill.getDamageRate();
                logs.add("技能觸發：" + skill.getName());
            }
        }

        int finalDamage = (int) (baseDamage * critMultiplier * skillMultiplier);

        logs.add("造成 " + finalDamage + " 傷害");

        return Math.max(finalDamage, 1);
    }
    
    private boolean isDodged(PlayerStats stats, List<String> logs) {

    	double dodgeRate = stats.getDodgeRate();

        if (stats.getSkill() != null) {
            dodgeRate += stats.getSkill().getDodgeBonus();
        }

        boolean dodged = Math.random() < dodgeRate;

        if (dodged) {
            logs.add("成功閃避攻擊！");
        }

        return dodged;
    }
    
    private boolean isHit(PlayerStats stats, List<String> logs) {

        double hitRate = 0.85; // 基礎 85%
        hitRate += stats.getAgility() * 0.002; // 敏捷影響

        if (stats.getSkill() != null) {
            Skill skill = stats.getSkill();
            if (skill != null && skill.getType() == SkillType.PASSIVE) {
            	hitRate += skill.getHitBonus();
            }
        }

        boolean hit = Math.random() < hitRate;

        if (!hit) {
            logs.add("攻擊未命中！");
        }

        return hit;
    }
    
    private boolean useSkillIfAvailable(Player player, Monster monster, List<String> logs) {

        List<PlayerSkill> skills = playerSkillRepo.findByPlayer_Id(player.getId());

        for (PlayerSkill ps : skills) {

            Skill skill = ps.getSkill();

            // 只處理主動技能
            if (skill.getType() != SkillType.ACTIVE) continue;

            // 冷卻中不能用
            if (ps.getCooldownRemaining() > 0) continue;

            // 觸發機率
            if (Math.random() > skill.getTriggerRate()) continue;

            // === 技能發動 ===
            int dmg = (int)(player.getAttack() * skill.getDamageRate());
//            monster.takeDamage(dmg);

            logs.add("技能【" + skill.getName() + "】發動，造成 " + dmg + " 傷害");

            // 設定冷卻
            ps.setCooldownRemaining(skill.getCooldown());
            playerSkillRepo.save(ps);

            return true; // 本回合已出手
        }

        return false; // 沒技能出手
    }
    
    private void decreaseSkillCooldown(Long playerId) {
        List<PlayerSkill> skills = playerSkillRepo.findByPlayer_Id(playerId);

        for (PlayerSkill ps : skills) {
            if (ps.getCooldownRemaining() > 0) {
                ps.setCooldownRemaining(ps.getCooldownRemaining() - 1);
            }
        }

        playerSkillRepo.saveAll(skills);
    }
    
    private int applySkillIfTriggered(int baseDamage, List<String> logs) {
    	
    	// B-12-6：暫時使用「單一技能示範」
        Skill skill = new Skill();
        skill.setName("強力一擊");
        skill.setDamageRate(1.5);
        skill.setTriggerRate(0.25); // 25% 機率

        // 技能是否觸發
        if (Math.random() < skill.getTriggerRate()) {
            int dmg = (int) (baseDamage * skill.getDamageRate());
            logs.add("技能【" + skill.getName() + "】發動！傷害提升為 " + dmg);
            return dmg;
        }

        // 未觸發 → 原傷害
        return baseDamage;
    	
    }

}
