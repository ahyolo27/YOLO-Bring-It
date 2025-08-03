package com.yolo.bringit.gameservice.dto.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlockedMemberInfo {
    private Long memberUid;
    private String nickname;
}
