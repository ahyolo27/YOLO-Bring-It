package com.yolo.bringit.gameservice.dto.stomp;

import com.yolo.bringit.gameservice.dto.inGameScore.InGameScoreResponseDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class StompDto {

    @Builder
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantNotificationDto {
        private Long senderId;
        private Long roomId;
        private String senderNickname;
        private String message;
    }

    @Builder
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GameStartNotificationDto {
        private String type;
        private Long roomId;
        private Integer roundIdx;

        // epoch ms
        private Long serverNow; // 클라이언트 offset 보정용
        private Long startAt;
        private Integer durationMs;
    }

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GameEndNotificationDto {
        private String type;
        private Long roomId;
        private Integer roundIdx;

        private Long serverNow;
        private Long endAt;

        private List<InGameScoreResponseDto.FinalResult> leaderboard;
    }
}
