package com.yolo.bringit.gameservice.service.game;

import com.yolo.bringit.gameservice.domain.game.GameTime;
import com.yolo.bringit.gameservice.repository.game.GameTimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class GameTimeServiceImpl implements GameTimeService {

    private final GameTimeRepository gameTimeRepository;

    @Override
    public LocalDateTime getStartTime(Long roomId, Long gameCode) {
        return gameTimeRepository.findByRoomIdAndGameCode(roomId, gameCode)
                .map(GameTime::getStartTime)
                .orElse(null);
    }

    @Override
    public GameTime get(Long roomId, Long gameCode) {
        return gameTimeRepository.findByRoomIdAndGameCode(roomId, gameCode)
                .orElse(null);
    }
}
