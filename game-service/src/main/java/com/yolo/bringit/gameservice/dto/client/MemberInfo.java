package com.yolo.bringit.gameservice.dto.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MemberInfo {
    private Long memberUid;
    private String name;
    private String email;
    private String nickname;
    private String intro;
}
