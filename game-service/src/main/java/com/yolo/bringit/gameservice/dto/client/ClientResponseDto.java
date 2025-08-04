package com.yolo.bringit.gameservice.dto.client;

import lombok.*;

public class ClientResponseDto {
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BlockedMemberInfo {
        private Long memberUid;
        private String nickname;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberInfo {
        private Long memberUid;
        private String name;
        private String email;
        private String nickname;
        private String intro;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreInfo {
        private Long userId;
        private String nickname;
        private Integer rank;
        private Integer totalScore;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class MemberSimpleInfo {
        private Long memberUid;
        private String nickname;
        private Integer score;
        private boolean isDeleted;
    }
}
