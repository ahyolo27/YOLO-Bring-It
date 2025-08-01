package com.yolo.bringit.userservice.repository.item;

import com.yolo.bringit.userservice.domain.item.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
    Optional<Item> findByName(String name);
    List<Item> findByItemCategory_CategoryCode(String categoryCode);
}
