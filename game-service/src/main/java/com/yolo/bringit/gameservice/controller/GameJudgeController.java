package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.service.ai.AiService;
import com.yolo.bringit.gameservice.service.ai.NonAiService;
import com.yolo.bringit.gameservice.util.ResponseHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/game-judges")
public class GameJudgeController {

    private final AiService aiService;
    private final NonAiService nonAiService;
    private final ResponseHandler responseHandler;

    @PostMapping("/{room-id}/{round-idx}/{game-code}")
    public ResponseEntity<?> judgeGame(@PathVariable("room-id") Long roomId, @PathVariable("round-idx") Integer roundIdx, @PathVariable("game-code") Long gameCode, @RequestHeader("X-MEMBER-UID") Long userId, @RequestParam Map<String, String> request) {
        try {
            switch (gameCode.toString()) {
                case "1":
                    // Bring It!
                    return responseHandler.success(aiService.detectObject(roomId, roundIdx, request.get("imagePath"), userId, request.get("targetItem")));
                case "2":
                    // Face It!
                    return responseHandler.success(aiService.analyzeFaceEmotion(roomId, roundIdx,request.get("imagePath"), userId, request.get("doEmotion")));
                case "3":
                    // Color Killer
                    return responseHandler.success(nonAiService.calculateColorScore(roomId, roundIdx,request.get("imagePath"), userId, Integer.parseInt(request.get("r")), Integer.parseInt(request.get("g")), Integer.parseInt(request.get("b"))));
                case "4":
                    // Draw It!
                    return responseHandler.success(aiService.checkPictureSimilarity(roomId, roundIdx,request.get("imagePath"), userId, request.get("targetPicture")));
//                case "5":
//                    // Blink Battle
                case "6":
                    // Sound It!
                    return responseHandler.success(aiService.checkVoiceSimilarity(roomId, roundIdx,request.get("targetAudioPath"), request.get("userAudioPath"), userId, request.get("language")));
//                case "7":
//                    // Trap Word
//                case "8":
//                    // Time Sniper
//                case "9":
//                    // The Fastest Finger
//                case "10":
//                    // Head Banging
                default:
                    return responseHandler.fail("해당하는 게임이 없습니다.", HttpStatus.BAD_REQUEST);
            }
        }catch(Exception e){
            log.error("게임 판정 과정 실패", e);
            return responseHandler.fail("게임 판정 과정에서 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
