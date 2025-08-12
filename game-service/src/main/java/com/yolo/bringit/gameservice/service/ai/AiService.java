package com.yolo.bringit.gameservice.service.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.yolo.bringit.gameservice.client.AiClient;
import com.yolo.bringit.gameservice.dto.ai.AiResponseDto;
import face_analysis.FaceAnalysis;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import object_detect.ObjectDetection;
import org.springframework.stereotype.Service;
import picture_similar.PictureSimilar;
import voice_grade.VoiceGrade;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@RequiredArgsConstructor
public class AiService {

    private final AiClient aiClient;

    public AiResponseDto.ObjectDetectionInfo detectObject(Long roomId, Integer roundIdx, String imagePath, Long userId, String targetItem) {
        try {
            ObjectDetection.DetectResponse response = aiClient.detectObject(imagePath, targetItem);

            JsonObject status = JsonParser.parseString(response.getStatus()).getAsJsonObject();
            JsonObject result = status.getAsJsonObject("result");

            return AiResponseDto.ObjectDetectionInfo.builder()
                    .userId(userId)
                    .result(result == null ? null : result.toString())
                    .build();
        } catch (Exception e) {
            return AiResponseDto.ObjectDetectionInfo.builder()
                    .userId(userId)
                    .error("Error in object detection: " + e.getMessage())
                    .build();
        }
    }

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

    public AiResponseDto.PictureSimilarityInfo checkPictureSimilarity(Long roomId, Integer roundIdx, String imagePath, Long userId, String targetPicture) {
        try {
            PictureSimilar.CheckSimilarityResponse response = aiClient.checkSimilarity(imagePath, targetPicture);

            JsonObject status = JsonParser.parseString(response.getStatus()).getAsJsonObject();
            JsonObject result = status.getAsJsonObject("result");
            JsonObject similarityPercent = status.getAsJsonObject("similarity_percent");

            return AiResponseDto.PictureSimilarityInfo.builder()
                    .userId(userId)
                    .result(result == null ? null : result.toString())
                    .similarityPercent(similarityPercent == null ? null : similarityPercent.toString())
                    .build();
        } catch (Exception e) {
            return AiResponseDto.PictureSimilarityInfo.builder()
                    .userId(userId)
                    .error("Error in picture similarity: " + e.getMessage())
                    .build();
        }
    }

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
}