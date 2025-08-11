package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.ai.FaceAnalysisResponseDto;
import com.yolo.bringit.gameservice.dto.ai.ObjectDetectionResponseDto;
import com.yolo.bringit.gameservice.dto.ai.PictureSimilarResponseDto;
import com.yolo.bringit.gameservice.dto.ai.VoiceGradeResponseDto;
import com.yolo.bringit.gameservice.service.ai.AiService;
import face_analysis.FaceAnalysis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {
    @Autowired
    private AiService aiService;

    @PostMapping("/detect-object")
    public ObjectDetectionResponseDto detectObject(
            @RequestParam String imagePath,
            @RequestParam int userId,
            @RequestParam String targetItem) {
        return aiService.detectObject(imagePath, userId, targetItem);
    }

    @PostMapping("/face-analysis")
    public FaceAnalysisResponseDto analyzeFace(
            @RequestParam String imagePath,
            @RequestParam int userId, // String → int
            @RequestParam String doEmotion) {
        return aiService.analyzeFaceEmotion(imagePath, userId, doEmotion);
    }

    @PostMapping("/check-similarity")
    public PictureSimilarResponseDto checkSimilarity(
            @RequestParam String imagePath,
            @RequestParam int userId,
            @RequestParam String targetPicture) {
        return aiService.checkSimilarity(imagePath, userId, targetPicture);
    }

    @PostMapping("/check-voice-similarity")
    public VoiceGradeResponseDto checkVoiceSimilarity(
            @RequestParam String targetAudioPath,
            @RequestParam String userAudioPath,
            @RequestParam int userId,
            @RequestParam(defaultValue = "ko-KR") String language) {
        return aiService.checkVoiceSimilarity(targetAudioPath, userAudioPath, userId, language);
    }

}