package com.yolo.bringit.userservice.repository.member;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.yolo.bringit.userservice.domain.member.ItemMember;
import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.domain.member.QMember;
import jakarta.persistence.EntityManager;

import java.util.List;

import static com.yolo.bringit.userservice.domain.file.QYoloFile.*;
import static com.yolo.bringit.userservice.domain.item.QItem.*;
import static com.yolo.bringit.userservice.domain.item.QItemCategory.*;
import static com.yolo.bringit.userservice.domain.item.QItemFile.*;
import static com.yolo.bringit.userservice.domain.member.QItemMember.*;

public class ItemMemberRepositoryImpl implements ItemMemberRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    public ItemMemberRepositoryImpl(EntityManager em) {
        this.queryFactory = new JPAQueryFactory(em);
    }

    @Override
    public List<ItemMember> findAllByMemberAndItemCategoryCode(Member member, String categoryCode) {
        return queryFactory
                .selectFrom(itemMember).distinct()
                .join(itemMember.member, QMember.member).fetchJoin()           // 필요 시 fetchJoin
                .join(itemMember.item, item).fetchJoin()
                .join(item.itemCategory, itemCategory).fetchJoin()
                .leftJoin(item.itemFiles, itemFile).fetchJoin()
                .leftJoin(itemFile.yoloFile, yoloFile).fetchJoin()
                .where(
                        memberEq(member),
                        itemCategoryCodeEq(categoryCode)
                )
                .fetch();
    }

    private BooleanExpression itemCategoryCodeEq(String code) {
        return (code == null || code.isBlank()) ? null : itemCategory.categoryCode.eq(code);
    }

    private BooleanExpression memberEq(Member m) {
        return (m == null) ? null : itemMember.member.eq(m);
    }

}
