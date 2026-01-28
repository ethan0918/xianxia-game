package com.xianxia.game.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.xianxia.game.entity.Item;

public interface ItemRepository extends JpaRepository<Item, Long> {

}
