package com.yolo.bringit.gameservice.dto.gRpc;

import lombok.Data;
import java.util.List;

@Data
public class ObjectDetectionResponseDto {
    private List<String> detectedObjects;
}