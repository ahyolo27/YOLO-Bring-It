package com.yolo.bringit.userservice.service.member;

import com.yolo.bringit.userservice.domain.item.Item;
import com.yolo.bringit.userservice.domain.member.ItemMember;
import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.dto.itemMember.ItemMemberRequestDto;
import com.yolo.bringit.userservice.repository.item.ItemRepository;
import com.yolo.bringit.userservice.repository.member.ItemMemberRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemMemberServiceImpl implements ItemMemberService {
    private final ItemRepository itemRepository;
    private final ItemMemberRepository itemMemberRepository;

    @Override
    @Transactional
    public ItemMember purchaseItem(ItemMemberRequestDto.PurchaseItem purchaseItem, Member member) {
        // 1. 해당 아이템이 존재하나 확인
        Optional<Item> optionalItem = itemRepository.findById(purchaseItem.getItemId());

        if (!optionalItem.isEmpty()) { // 아이템이 존재하면
            ItemMember createdItemMember = itemMemberRepository.save(ItemMember.builder()
                    .item(optionalItem.get())
                    .member(member)
                    .build());

            return createdItemMember;
        }

        return null;
    }

    @Override
    public List<ItemMember> getItemsByCategory(String categoryCode, Member member) {
        return itemMemberRepository.findAllByMemberAndItem_ItemCategory_CategoryCode(member, categoryCode);
    }

    @Override
    @Transactional
    public ItemMember toggleItemEquip(Long itemMemberUid, Member member) {
        ItemMember targetItem = itemMemberRepository.findByItemMemberUidAndMember(itemMemberUid, member)
                .orElseThrow(() -> new IllegalArgumentException("아이템이 존재하지 않거나 보유하고 있지 않습니다."));

        String categoryCode = targetItem.getItem().getItemCategory().getCategoryCode();

        if (Boolean.TRUE.equals(targetItem.getIsEquipped())) {
            targetItem.setEquipped(false);
        } else {
            itemMemberRepository.findByMemberAndItem_ItemCategory_CategoryCodeAndIsEquippedTrue(member, categoryCode)
                    .ifPresent(otherItem -> otherItem.setEquipped(false));
            targetItem.setEquipped(true);
        }
        return targetItem;
    }
}
