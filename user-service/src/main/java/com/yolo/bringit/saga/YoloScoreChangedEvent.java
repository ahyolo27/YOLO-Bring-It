package com.yolo.bringit.saga;

import lombok.Builder;

@Builder
public class YoloScoreChangedEvent {
    public Long userId;
    public String state;
}
