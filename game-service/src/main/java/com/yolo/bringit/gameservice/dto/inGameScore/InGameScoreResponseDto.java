package com.yolo.bringit.gameservice.dto.inGameScore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class InGameScoreResponseDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FinalResult {
        private Long memberId;
        private String nickname;
        private int rank;
        private int totalScore;
    }
}
