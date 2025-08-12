package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.ai.FaceAnalysisResponseDto;
import com.yolo.bringit.gameservice.dto.ai.ObjectDetectionResponseDto;
import com.yolo.bringit.gameservice.dto.ai.PictureSimilarResponseDto;
import com.yolo.bringit.gameservice.dto.ai.VoiceGradeResponseDto;
import com.yolo.bringit.gameservice.service.ai.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/ai")
public class AiController {
    @Autowired
    private AiService aiService;

    @PostMapping("/detect-object")
    public ObjectDetectionResponseDto detectObject(
            @RequestParam String imagePath,
            @RequestParam String targetItem) {
        return aiService.detectObject(imagePath, targetItem);
    }

    @PostMapping("/face-analysis")
    public FaceAnalysisResponseDto analyzeFace(
            @RequestParam String imagePath,
            @RequestParam String doEmotion) {
        return aiService.analyzeFaceEmotion(imagePath, doEmotion);
    }

    @PostMapping("/check-similarity")
    public PictureSimilarResponseDto checkSimilarity(
            @RequestParam String imagePath,
            @RequestParam String targetPicture) {
        return aiService.checkSimilarity(imagePath, targetPicture);
    }

    @PostMapping("/check-voice-similarity")
    public VoiceGradeResponseDto checkVoiceSimilarity(
            @RequestParam String targetAudioPath,
            @RequestParam String userAudioPath,
            @RequestParam(defaultValue = "ko-KR") String language) {
        return aiService.checkVoiceSimilarity(targetAudioPath, userAudioPath, language);
    }
}