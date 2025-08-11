package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.ai.ColorScoreResponseDto;
import com.yolo.bringit.gameservice.service.ai.NonAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/non-ai")
public class NonAiController {

    @Autowired
    private NonAiService nonAiService;

    @PostMapping("/color-score")
    public ColorScoreResponseDto getColorScore(
            @RequestParam String imagePath,
            @RequestParam int userId,
            @RequestParam int r,
            @RequestParam int g,
            @RequestParam int b) {
        return nonAiService.calculateColorScore(imagePath, userId, r, g, b);
    }

}