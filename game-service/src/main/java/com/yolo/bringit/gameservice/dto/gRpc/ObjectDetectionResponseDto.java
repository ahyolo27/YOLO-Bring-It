package com.yolo.bringit.gameservice.dto.gRpc;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ObjectDetectionResponseDto {
    @JsonProperty("userId")
    private int userId;

    @JsonProperty("result")
    private String result;

    @JsonProperty("error")
    private String error;
}