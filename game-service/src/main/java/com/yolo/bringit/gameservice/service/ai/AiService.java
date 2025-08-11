package com.yolo.bringit.gameservice.service.ai;

import com.yolo.bringit.gameservice.client.AiClient;
import com.yolo.bringit.gameservice.dto.ai.FaceAnalysisResponseDto;
import com.yolo.bringit.gameservice.dto.ai.ObjectDetectionResponseDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yolo.bringit.gameservice.dto.ai.PictureSimilarResponseDto;
import com.yolo.bringit.gameservice.dto.ai.VoiceGradeResponseDto;
import face_analysis.FaceAnalysis;
import object_detect.ObjectDetection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import picture_similar.PictureSimilar;
import voice_grade.VoiceGrade;

@Service
public class AiService {
    @Autowired
    private AiClient aiClient; // 이 필드가 null이 아님을 확인

    public ObjectDetectionResponseDto detectObject(String imagePath, int userId, String targetItem) {
        try {
            ObjectDetection.DetectResponse response = aiClient.detectObject(imagePath, userId, targetItem);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.getStatus(), ObjectDetectionResponseDto.class);
        } catch (Exception e) {
            ObjectDetectionResponseDto dto = new ObjectDetectionResponseDto();
            dto.setError("Error in object detection: " + e.getMessage());
            return dto;
        }
    }

    public FaceAnalysisResponseDto analyzeFaceEmotion(String imagePath, int userId, String doEmotion) {
        try {
            FaceAnalysis.AnalyzeEmotionResponse response = aiClient.analyzeFaceEmotion(imagePath, userId, doEmotion);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.getStatus(), FaceAnalysisResponseDto.class);
        } catch (Exception e) {
            FaceAnalysisResponseDto dto = new FaceAnalysisResponseDto();
            dto.setError("Error in face analysis: " + e.getMessage());
            return dto;
        }
    }

    public PictureSimilarResponseDto checkSimilarity(String imagePath, int userId, String targetPicture) {
        try {
            PictureSimilar.CheckSimilarityResponse response = aiClient.checkSimilarity(imagePath, userId, targetPicture);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.getStatus(), PictureSimilarResponseDto.class);
        } catch (Exception e) {
            PictureSimilarResponseDto dto = new PictureSimilarResponseDto();
            dto.setError("Error in picture similarity: " + e.getMessage());
            return dto;
        }
    }

    public VoiceGradeResponseDto checkVoiceSimilarity(String targetAudioPath, String userAudioPath, int userId, String language) {
        try {
            VoiceGrade.CheckSimilarityResponse response = aiClient.checkVoiceSimilarity(targetAudioPath, userAudioPath, userId, language);
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.getStatus(), VoiceGradeResponseDto.class);
        } catch (Exception e) {
            VoiceGradeResponseDto dto = new VoiceGradeResponseDto();
            dto.setError("Error in voice similarity: " + e.getMessage());
            return dto;
        }
    }

}