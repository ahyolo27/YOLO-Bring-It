package com.yolo.bringit.gameservice.service.game;

import com.yolo.bringit.gameservice.domain.game.Game;

public interface InGameRoundService {
    void createGameRounds(Long roomId);
    Game getGameByRound(Long roomId, Integer roundIdx);
}
