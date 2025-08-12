package com.yolo.bringit.gameservice.repository.game;

import com.yolo.bringit.gameservice.domain.game.GameTime;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface GameTimeRepository extends CrudRepository<GameTime, String> {
    Optional<GameTime> findByRoomIdAndGameCode(Long roomId, Long gameCode);
}
