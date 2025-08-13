package com.yolo.bringit.gameservice.domain.game;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.index.Indexed;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@RedisHash(value = "gametime")
public class GameTime implements Serializable {
    @Id
    private String key;                // "room:{roomId}:game:{gameCode}"

    @Indexed
    private Long roomId;

    @Indexed
    private Long gameCode;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Redis 키 자체의 TTL(초). endTime - now 로 계산해서 저장.
    @TimeToLive
    private Long ttlSeconds;
}
