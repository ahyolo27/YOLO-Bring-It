package com.yolo.bringit.userservice.dto.member;

import lombok.*;

public class MemberResponseDto {
    @Builder
    @Getter
    @AllArgsConstructor
    public static class MemberInfo {
        private Long memberUid;
        private String name;
        private String email;
        private String nickname;
        private String intro;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BlockedMemberInfo {
        private Long memberUid;
        private String nickname;
    }
}
