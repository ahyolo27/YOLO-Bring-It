package com.yolo.bringit.gameservice.domain.game;

import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.redis.core.RedisHash;

@Getter
@RedisHash("game_round")
public class InGameRound {

    @Id
    private String id;
    private Long roomId;
    private Integer roundIdx;
    private Long gameCode;

    @Builder
    public InGameRound(Long roomId, Integer roundIdx, Long gameCode) {
        this.id = roomId+":"+roundIdx;
        this.roomId = roomId;
        this.roundIdx = roundIdx;
        this.gameCode = gameCode;
    }
}
