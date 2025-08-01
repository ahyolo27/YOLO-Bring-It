package com.yolo.bringit.userservice.service.achievement;

import com.yolo.bringit.userservice.domain.achievement.Achievement;
import com.yolo.bringit.userservice.domain.achievement.AchievementMember;
import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.dto.achievement.AchievementResponseDto;
import com.yolo.bringit.userservice.repository.achievement.AchievementMemberRepository;
import com.yolo.bringit.userservice.repository.achievement.AchievementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {
    private final AchievementRepository achievementRepository;
    private final AchievementMemberRepository achievementMemberRepository;


    @Override
    public AchievementResponseDto.AchievementList getAchievements(Member member) {
        Long memberUid = member.getMemberUid();

        // 전체 업적
        List<Achievement> allAchievements = achievementRepository.findAll();

        // 내가 달성한 업적들
        Set<Long> myAchievementIds = achievementMemberRepository.findByMember_MemberUid(memberUid)
                .stream()
                .map(am -> am.getAchievement().getAchievementUid())
                .collect(Collectors.toSet());

        // 플래그 설정
        List<AchievementResponseDto.AchievementInfo> achievementInfos = allAchievements.stream()
                .map(achievement -> AchievementResponseDto.AchievementInfo.builder()
                        .achievement(achievement)
                        .hasAchievement(myAchievementIds.contains(achievement.getAchievementUid()))
                        .build())
                .toList();

        // 달성률 계산
        double rate = allAchievements.isEmpty() ? 0.0 :
                (double) myAchievementIds.size() / allAchievements.size() * 100.0;

        // 결과 반환
        return AchievementResponseDto.AchievementList.builder()
                .achievements(achievementInfos)
                .achievementRate(rate)
                .build();
    }


    @Override
    public void acquireAchievements(Member member, Long achievementId) {
        //이미 취득한 업적인지 확인
        boolean alreadyExists = achievementMemberRepository
                .existsByMember_MemberUidAndAchievement_AchievementUid(member.getMemberUid(), achievementId);
        if (alreadyExists) return;

        Achievement achievement = achievementRepository.findById(achievementId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 업적입니다."));

        AchievementMember achievementMember = AchievementMember.builder()
                .achievement(achievement)
                .member(member)
                .build();

        achievementMemberRepository.save(achievementMember);
    }
}
