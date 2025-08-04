package com.yolo.bringit.gameservice.client;

import com.yolo.bringit.gameservice.dto.ResponseDto;
import com.yolo.bringit.gameservice.dto.client.ClientResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name="user-service")
public interface UserServiceClient {

    // user
    @GetMapping("/users/{member-id}")
    ResponseDto<ClientResponseDto.MemberInfo> getMember(@PathVariable("member-id") Long memberId);

    @PostMapping("/users/bulk-update-score")
    ResponseDto<Void> bulkUpdateScore(@RequestBody MemberRequestDto.UpdateFinalScore updateFinalScore);

    // blocked member
    @GetMapping("/blocked-members/list")
    ResponseDto<List<ClientResponseDto.BlockedMemberInfo>> getBlockedUsers();

}
