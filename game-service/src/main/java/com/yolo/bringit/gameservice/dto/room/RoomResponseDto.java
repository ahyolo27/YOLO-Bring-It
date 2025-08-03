package com.yolo.bringit.gameservice.dto.room;

import lombok.*;

public class RoomResponseDto {
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomInfo {
        private Long roomUid;
        private Boolean isJoinable;
        // private String managerNickname;
        // todo managerNickname이 필요한지 물어보기
        private Integer roundNum;
        private String roomType;
    }
}
