package com.yolo.bringit.gameservice.dto.ai;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DetectRequest {
    private Long roomId;
    private Integer roundIdx;
    private String image; // Base64 문자열
    private String targetItem;
    private Long userId;
}
