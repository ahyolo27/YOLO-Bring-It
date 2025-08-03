package com.yolo.bringit.gameservice.client;

import com.yolo.bringit.gameservice.dto.ResponseDto;
import com.yolo.bringit.gameservice.dto.client.BlockedMemberInfo;
import com.yolo.bringit.gameservice.dto.client.MemberInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name="user-service")
public interface UserServiceClient {

    // user
    @GetMapping("/users/{member-id}")
    ResponseDto<MemberInfo> getMember(@PathVariable("member-id") Long memberId);

    // blocked member
    @GetMapping("/blocked-members/list")
    ResponseDto<List<BlockedMemberInfo>> getBlockedUsers();


}
