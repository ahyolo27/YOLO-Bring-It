package com.yolo.bringit.gameservice.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PictureSimilarResponseDto {

    @JsonProperty("result")
    private String result;

    @JsonProperty("similarity_percent")
    private String similarityPercent;

    @JsonProperty("error")
    private String error;
}