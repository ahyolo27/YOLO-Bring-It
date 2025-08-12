package com.yolo.bringit.gameservice.service.game;

import com.yolo.bringit.gameservice.domain.game.GameTime;

import java.time.LocalDateTime;

public interface GameTimeService {
    LocalDateTime getStartTime(Long roomId, Long gameCode);
    GameTime get(Long roomId, Long gameCode);
}
