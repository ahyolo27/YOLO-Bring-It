package com.yolo.bringit.gameservice.dto.gRpc;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class VoiceGradeResponseDto {
    @JsonProperty("userId")
    private int userId;

    @JsonProperty("result")
    private String result;

    @JsonProperty("target_text")
    private String targetText;

    @JsonProperty("user_text")
    private String userText;

    @JsonProperty("text_score_percent")
    private double textScorePercent;

    @JsonProperty("audio_score_percent")
    private double audioScorePercent;

    @JsonProperty("overall_score_percent")
    private double overallScorePercent;

    @JsonProperty("error")
    private String error;
}