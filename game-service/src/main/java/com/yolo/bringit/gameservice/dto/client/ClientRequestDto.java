package com.yolo.bringit.gameservice.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ClientRequestDto {
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public class FinalScorePacket {
        long userId;
        int finalScore;
        int finalXp;
        int finalCoin;
        int currentRank;
        int totalScore;
    }
}
