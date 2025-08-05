package com.yolo.bringit.gameservice.service.game;

import com.yolo.bringit.gameservice.dto.inGameScore.InGameScoreResponseDto;

import java.util.List;

public interface InGameScoreService {
    List<InGameScoreResponseDto.FinalResult> saveScore(Long gameCode, Long roomId, Long memberId, int score);
    List<InGameScoreResponseDto.FinalResult> saveFinalScore(Long userId, Long roomId);
    void saveYoloUp(Long roomId, Long memberId);
    void saveYoloDown(Long roomId, Long memberId);
}
