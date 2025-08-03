package com.yolo.bringit.gameservice.dto.ranking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class RankingResponseDto {
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GameRanking {
        private int place;
        private String nickname;
        private int score;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GameRankingPage {
        private GameRanking myRanking;
        private List<GameRanking> rankings;
        private boolean hasNext;
    }
}
