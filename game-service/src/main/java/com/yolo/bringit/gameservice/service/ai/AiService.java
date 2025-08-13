package com.yolo.bringit.gameservice.service.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yolo.bringit.gameservice.client.AiClient;
import com.yolo.bringit.gameservice.domain.game.BringIt;
import com.yolo.bringit.gameservice.domain.game.DrawIt;
import com.yolo.bringit.gameservice.domain.game.GameTime;
import com.yolo.bringit.gameservice.dto.ai.AiResponseDto;
import com.yolo.bringit.gameservice.repository.game.BringItRepository;
import com.yolo.bringit.gameservice.repository.game.DrawItRepository;
import com.yolo.bringit.gameservice.repository.room.RoomMemberRepository;
import com.yolo.bringit.gameservice.service.game.GameService;
import com.yolo.bringit.gameservice.service.game.GameTimeService;
import com.yolo.bringit.gameservice.service.game.InGameScoreService;
import com.yolo.bringit.gameservice.domain.file.YoloFile;
import com.yolo.bringit.gameservice.util.S3UploaderUtil;
import face_analysis.FaceAnalysis;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import object_detect.ObjectDetection;
import picture_similar.PictureSimilar;
import voice_grade.VoiceGrade;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import picture_similar.PictureSimilar;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final AiClient aiClient;
    private final S3UploaderUtil s3UploaderUtil;
    private final ObjectMapper objectMapper;
    private final BringItRepository bringItRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final InGameScoreService inGameScoreService;
    private final GameTimeService gameTimeService;
    private final DrawItRepository drawItRepository;
    private final GameService gameService;

    public AiResponseDto.ObjectDetectionInfo detectObject(
            Long roomId, Integer roundIdx, MultipartFile image, Long userId, String targetItem
    ) {
        try {
            ObjectDetection.DetectResponse response = aiClient.detectObject(image, targetItem);
            Map<String, Object> status = objectMapper.readValue(response.getStatus(), Map.class);
            String result = (String) status.get("result");
            String error = (String) status.get("error");

            AiResponseDto.ObjectDetectionInfo.ObjectDetectionInfoBuilder builder = AiResponseDto.ObjectDetectionInfo.builder()
                    .userId(userId)
                    .result(result)
                    .error(error);

            if (!"PASS".equalsIgnoreCase(result)) {
                return builder.error("FAIL: 실패 처리된 이미지입니다.").build();
            }

            // 게임 시간 검증
            GameTime gameTime = gameTimeService.get(roomId, roundIdx);
//            if (gameTime == null) {
//                return builder.error("FAIL: GameTime이 존재하지 않습니다.").build();
//            }

            Long now = System.currentTimeMillis();
//            if (now < gameTime.getStartAt() || now > gameTime.getEndAt()) {
//                return builder.error("FAIL: 제한시간 외 제출입니다.").build();
//            }

            // S3 업로드
            YoloFile yoloFile = s3UploaderUtil.uploadFile(image, "image");
            log.info("S3 업로드 성공: {}", yoloFile.getPath());

            // 게임 결과 저장
            BringIt detectionResult = BringIt.builder()
                    .key("room:" + roomId + ":member:" + userId)
                    .roomId(roomId)
                    .memberId(userId)
                    .result(result)
                    .timestamp(LocalDateTime.now())
                    .build();
            bringItRepository.save(detectionResult);

            // 스코어링
            long totalMembers = roomMemberRepository.countByRoom_RoomUid(roomId);
            long submittedMembers = bringItRepository.findByRoomId(roomId).size();
            if (submittedMembers == totalMembers) {
                inGameScoreService.BringitprocessScoring(roomId);
                gameService.gameEndSocket(roomId, roundIdx, 1L);
            }

            // TODO: 스케줄링으로 timeout 시 BringitprocessScoring 호출
            return builder.build();
        } catch (Exception e) {
            log.error("Object detection error: {}", e.getMessage());
            return AiResponseDto.ObjectDetectionInfo.builder()
                    .userId(userId)
                    .result("FAIL")
                    .error("gRPC 호출 또는 S3 업로드 실패: " + e.getMessage())
                    .build();
        }
    }
/*
    public AiResponseDto.FaceAnalysisInfo analyzeFaceEmotion(Long roomId, Integer roundIdx, String imagePath, Long userId, String doEmotion) {
        try {
            FaceAnalysis.AnalyzeEmotionResponse response = aiClient.analyzeFaceEmotion(imagePath, doEmotion);

            JsonObject status = JsonParser.parseString(response.getStatus()).getAsJsonObject();
            JsonObject result = status.getAsJsonObject("result");
            JsonArray topEmotions = status.getAsJsonArray("top_emotions");

            List<String> topEmotionList = topEmotions == null
                    ? List.of()
                    : StreamSupport.stream(topEmotions.spliterator(), false)
                    .map(JsonElement::getAsString)
                    .collect(Collectors.toList());

            return AiResponseDto.FaceAnalysisInfo.builder()
                    .userId(userId)
                    .result(result == null ? null : result.toString())
                    .topEmotions(topEmotionList)
                    .build();
        } catch (Exception e) {
            return AiResponseDto.FaceAnalysisInfo.builder()
                    .userId(userId)
                    .error("Error in face analysis: " + e.getMessage())
                    .build();
        }
    }

    */

    public AiResponseDto.PictureSimilarityInfo checkPictureSimilarity(Long roomId, Integer roundIdx, MultipartFile image, Long userId, String targetPicture) {
        try {
            PictureSimilar.CheckSimilarityResponse response = aiClient.checkSimilarity(image, targetPicture);
            Map<String, Object> status = objectMapper.readValue(response.getStatus(), Map.class);

            Object resultObj = status.get("result");
            Object percentObj = status.get("similarity_percent");
            String error      = status.get("error") != null ? String.valueOf(status.get("error")) : null;

            String resultJson   = (resultObj   != null) ? objectMapper.writeValueAsString(resultObj)   : null;
            String percentJson  = (percentObj  != null) ? objectMapper.writeValueAsString(percentObj)  : null;

            AiResponseDto.PictureSimilarityInfo.PictureSimilarityInfoBuilder builder =
                    AiResponseDto.PictureSimilarityInfo.builder()
                            .userId(userId)
                            .result(resultJson)
                            .similarityPercent(percentJson)
                            .error(error);

            if (!"PASS".equalsIgnoreCase(resultJson)) {
                return builder.error("FAIL: 실패 처리된 이미지입니다.").build();
            }

            GameTime gameTime = gameTimeService.get(roomId, roundIdx);
//            if (gameTime == null) {
//                return builder.error("FAIL: GameTime이 존재하지 않습니다.").build();
//            }

            Long now = System.currentTimeMillis();
//            if (now < gameTime.getStartAt() || now > gameTime.getEndAt()) {
//                return builder.error("FAIL: 제한시간 외 제출입니다.").build();
//            }

            YoloFile yoloFile = s3UploaderUtil.uploadFile(image, "image");
            log.info("S3 업로드 성공 (DrawIt): {}", yoloFile.getPath());

            DrawIt drawResult = DrawIt.builder()
                    .key("room:" + roomId + ":member:" + userId)
                    .roomId(roomId)
                    .memberId(userId)
                    .result(resultJson)
                    .similarity_percent(percentJson)
                    .timestamp(LocalDateTime.now())
                    .build();
            drawItRepository.save(drawResult);

            long totalMembers = roomMemberRepository.countByRoom_RoomUid(roomId);
            long submittedMembers = drawItRepository.findByRoomId(roomId).size();
            if (submittedMembers == totalMembers) {
                inGameScoreService.DrawitprocessScoring(roomId);
                gameService.gameEndSocket(roomId, roundIdx, 4L);
            }

            // TODO: 스케줄링으로 timeout 시 DrawitprocessScoring 호출
            return builder.build();
        } catch (Exception e) {
            log.error("check picture similar error: {}", e.getMessage());

            return AiResponseDto.PictureSimilarityInfo.builder()
                    .userId(userId)
                    .result("FAIL")
                    .error("gRPC 호출 또는 S3 업로드 실패: " + e.getMessage())
                    .build();
        }
    }

    /*

    public AiResponseDto.VoiceGradeInfo checkVoiceSimilarity(Long roomId, Integer roundIdx, String targetAudioPath, String userAudioPath, Long userId, String language) {
        try {
            VoiceGrade.CheckSimilarityResponse response = aiClient.checkVoiceSimilarity(targetAudioPath, userAudioPath, language);

            JsonObject status = JsonParser.parseString(response.getStatus()).getAsJsonObject();
            JsonObject result = status.getAsJsonObject("result");
            JsonObject targetText = status.getAsJsonObject("target_text");
            JsonObject userText = status.getAsJsonObject("user_text");
            JsonElement textScorePercent = status.get("text_score_percent");
            JsonElement audioScorePercent = status.getAsJsonObject("audio_score_percent");
            JsonElement overallScorePercent = status.getAsJsonObject("overall_score_percent");

            return AiResponseDto.VoiceGradeInfo.builder()
                    .userId(userId)
                    .result(result == null ? null : result.toString())
                    .targetText(targetText == null ? null : targetText.toString())
                    .userText(userText == null ? null : userText.toString())
                    .textScorePercent(textScorePercent == null ? null : textScorePercent.getAsDouble())
                    .audioScorePercent(audioScorePercent == null ? null : audioScorePercent.getAsDouble())
                    .overallScorePercent(overallScorePercent == null ? null : overallScorePercent.getAsDouble())
                    .build();
        } catch (Exception e) {
            return AiResponseDto.VoiceGradeInfo.builder()
                    .userId(userId)
                    .error("Error in voice similarity: " + e.getMessage())
                    .build();
        }
    }

 */
}