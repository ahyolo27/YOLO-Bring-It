package com.yolo.bringit.gameservice.service.game;

import com.yolo.bringit.gameservice.domain.game.Game;
import com.yolo.bringit.gameservice.domain.game.GameTime;
import com.yolo.bringit.gameservice.domain.game.InGameRound;
import com.yolo.bringit.gameservice.domain.room.Room;
import com.yolo.bringit.gameservice.repository.game.GameRepository;
import com.yolo.bringit.gameservice.repository.game.GameTimeRepository;
import com.yolo.bringit.gameservice.repository.game.InGameRoundRepository;
import com.yolo.bringit.gameservice.repository.room.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class InGameRoundServiceImpl implements InGameRoundService {
    private final InGameRoundRepository inGameRoundRepository;
    private final GameRepository gameRepository;
    private final RoomRepository roomRepository;
    private final GameTimeRepository gameTimeRepository;

    @Override
    public void createGameRounds(Long roomId) {
        Room room = roomRepository.findByRoomUid(roomId)
                .orElseThrow(() -> new IllegalArgumentException("해당 방이 존재하지 않습니다."));

        List<Long> gamePool = new ArrayList<>();
        for (Long i = 1L; i <= gameRepository.count(); i++) {
            gamePool.add(i);
            gamePool.add(i);
        }

        Collections.shuffle(gamePool);
        List<Long> gameList = gamePool.subList(0, room.getRoundNum());

        List<InGameRound> inGameRounds = new ArrayList<>();
        for (int i = 0; i < gameList.size(); i++) {
            inGameRounds.add(new InGameRound(roomId, i + 1, gameList.get(i)));
        }
        inGameRoundRepository.saveAll(inGameRounds);
    }

    @Override
    public Game getGameByRound(Long roomId, Integer roundIdx) {
        String id = roomId+":"+roundIdx;
        Long gameCode = inGameRoundRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("게임 라운드가 존재하지 않습니다.")).getGameCode();
        Game game = gameRepository.findByGameCode(gameCode)
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 게임입니다."));

        LocalDateTime startTime = LocalDateTime.now();
        int additionalSeconds;

        // gameCode별 n 값 분기
        switch (gameCode.intValue()) {
            case 1 -> additionalSeconds = 20;   // bring it: 20초
            case 2 -> additionalSeconds = 5;  // face it: 5초
            case 3 -> additionalSeconds = 20;   // color killer: 20초
            case 4 -> additionalSeconds = 20; // draw it: 20초
            default -> additionalSeconds = 0;
        }

        long totalSeconds = 3L + additionalSeconds; // 여유시간 3초 추가
        LocalDateTime endTime = startTime.plusSeconds(totalSeconds);

        long ttlSeconds = Duration.between(startTime, endTime).getSeconds();

        GameTime gameTime = GameTime.builder()
                .key("room:" + roomId + ":game:" + gameCode)
                .roomId(roomId)
                .gameCode(gameCode)
                .startTime(startTime)
                .endTime(endTime)
                .ttlSeconds(ttlSeconds)
                .build();

        gameTimeRepository.save(gameTime);

        return game;
    }
}
