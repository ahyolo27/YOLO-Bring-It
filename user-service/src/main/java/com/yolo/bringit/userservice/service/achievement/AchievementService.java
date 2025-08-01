package com.yolo.bringit.userservice.service.achievement;

import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.dto.achievement.AchievementResponseDto;

public interface AchievementService {
    AchievementResponseDto.AchievementList getAchievements(Member member);
    void acquireAchievements(Member member, Long achievementId);
}
