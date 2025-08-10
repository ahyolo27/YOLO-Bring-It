package com.yolo.bringit.userservice.repository.member;

import com.yolo.bringit.userservice.domain.member.ItemMember;
import com.yolo.bringit.userservice.domain.member.Member;

import java.util.List;

public interface ItemMemberRepositoryCustom {
    List<ItemMember> findAllByMemberAndItemCategoryCode(Member member, String categoryCode);
}
