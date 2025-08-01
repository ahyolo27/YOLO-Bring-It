package com.yolo.bringit.userservice.repository.member;

import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.yolo.bringit.userservice.domain.member.Friend;
import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.domain.member.QFriend;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class FriendRepositoryImpl implements FriendRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    QFriend friend = QFriend.friend;

    @Override
    public List<Friend> findAcceptedFriends(Member memberParam) {
        return jpaQueryFactory
                .selectFrom(friend)
                .where(
                        friend.isAccepted.isTrue()
                                .and(friend.sender.eq(memberParam)
                                        .or(friend.receiver.eq(memberParam)))
                )
                .fetch();
    }

    @Override
    public List<Member> searchFriendsByNickname(Member memberParam, String nickname) {
        return jpaQueryFactory
                .select(
                        new CaseBuilder()
                                .when(friend.sender.eq(memberParam)).then(friend.receiver)
                                .otherwise(friend.sender)
                )
                .from(friend)
                .where(
                        friend.isAccepted.isTrue()
                                .and(
                                        friend.sender.eq(memberParam)
                                                .or(friend.receiver.eq(memberParam))
                                )
                                .and(
                                        friend.sender.eq(memberParam)
                                                .and(friend.receiver.nickname.containsIgnoreCase(nickname))
                                                .or(
                                                        friend.receiver.eq(memberParam)
                                                                .and(friend.sender.nickname.containsIgnoreCase(nickname))
                                                )
                                )
                )
                .fetch();
    }
}
