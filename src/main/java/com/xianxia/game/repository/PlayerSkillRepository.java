package com.xianxia.game.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.xianxia.game.entity.PlayerSkill;

public interface PlayerSkillRepository extends JpaRepository<PlayerSkill, Long> {

    List<PlayerSkill> findByPlayer_Id(Long playerId);

}
