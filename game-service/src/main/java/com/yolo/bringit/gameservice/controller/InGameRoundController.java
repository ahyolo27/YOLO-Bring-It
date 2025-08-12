package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.game.GameResponseDto;
import com.yolo.bringit.gameservice.service.game.InGameRoundService;
import com.yolo.bringit.gameservice.util.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/in-game-rounds")
public class InGameRoundController {

    private final InGameRoundService inGameRoundService;
    private final ResponseHandler responseHandler;

    @Operation(summary = "해당 라운드의 게임 조회", description = "게임을 진행 중인 방에서 해당 라운드에 진행할 게임 정보를 반환합니다.")
    @GetMapping("/{room-id}/{round-idx}")
    public ResponseEntity<?> getGameByRound(@PathVariable("room-id") Long roomId, @PathVariable("round-idx") Integer roundIdx) {
        try {
            GameResponseDto.GameRoundInfo gameInfo = inGameRoundService.getGameByRound(roomId, roundIdx);
            return responseHandler.success(gameInfo);
        } catch(Exception e) {
            return responseHandler.fail("게임 불러오기에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
