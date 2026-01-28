package com.xianxia.game.service.impl;

import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xianxia.game.dto.CombatResponse;
import com.xianxia.game.entity.Player;
import com.xianxia.game.entity.PlayerStats;
import com.xianxia.game.repository.PlayerRepository;
import com.xianxia.game.repository.PlayerStatsRepository;
import com.xianxia.game.service.CombatService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CombatServiceImpl implements CombatService {

	private final PlayerRepository playerRepo;
    private final PlayerStatsRepository statsRepo;
    private final Random rand = new Random();

    @Override
    @Transactional
    public CombatResponse attack(Long attackerId, Long targetId) {

        Player attacker = playerRepo.findById(attackerId).orElseThrow();
        Player target = playerRepo.findById(targetId).orElseThrow();

        PlayerStats attackerStats = statsRepo.findByPlayer_Id(attackerId);
        PlayerStats targetStats = statsRepo.findByPlayer_Id(targetId);

        CombatResponse res = new CombatResponse();

        // 1. 閃避判定
        if (rand.nextDouble() < targetStats.getDodgeRate()) {
            res.setDodge(true);
            res.setDamage(0);
            res.setMessage("對方閃避了你的攻擊！");
            res.setAttackerHp(attacker.getHp());
            res.setTargetHp(target.getHp());
            return res;
        }

        // 2. 基礎傷害
        int damage = attacker.getAttack() - target.getDefense();
        if (damage < 1) damage = 1;

        // 3. 暴擊判定
        boolean crit = false;
        if (rand.nextDouble() < attackerStats.getCritRate()) {
            crit = true;
            damage *= attackerStats.getCritDamage();
        }

        // 4. 扣血
        int newHp = target.getHp() - damage;
        if (newHp < 0) newHp = 0;
        target.setHp(newHp);

        playerRepo.save(target);

        // 5. 回傳結果
        res.setDamage(damage);
        res.setCrit(crit);
        res.setDodge(false);

        res.setAttackerHp(attacker.getHp());
        res.setTargetHp(target.getHp());

        res.setMessage(
            crit ? "暴擊造成 " + damage + " 傷害！" :
                   "造成 " + damage + " 傷害！"
        );

        return res;
    }
	
}
