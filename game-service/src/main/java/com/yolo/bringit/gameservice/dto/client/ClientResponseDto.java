package com.yolo.bringit.gameservice.dto.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class ClientResponseDto {
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class BlockedMemberInfo {
        private Long memberUid;
        private String nickname;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class MemberInfo {
        private Long memberUid;
        private String name;
        private String email;
        private String nickname;
        private String intro;
    }
}
