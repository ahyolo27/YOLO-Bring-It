package com.yolo.bringit.gameservice.dto.gRpc;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PictureSimilarResponseDto {
    @JsonProperty("userId")
    private int userId;

    @JsonProperty("result")
    private String result;

    @JsonProperty("similarity_percent")
    private String similarityPercent;

    @JsonProperty("error")
    private String error;
}