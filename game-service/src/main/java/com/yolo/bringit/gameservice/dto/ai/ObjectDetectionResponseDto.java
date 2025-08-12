package com.yolo.bringit.gameservice.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ObjectDetectionResponseDto {

    @JsonProperty("result")
    private String result;

    @JsonProperty("error")
    private String error;
}