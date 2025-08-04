package com.yolo.bringit.gameservice.client;

import com.yolo.bringit.gameservice.dto.ResponseDto;
import com.yolo.bringit.gameservice.dto.client.ClientRequestDto;
import com.yolo.bringit.gameservice.dto.client.ClientResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

@FeignClient(name="user-service")
public interface UserServiceClient {

    // user
    @GetMapping("/users/{member-id}")
    ResponseDto<ClientResponseDto.MemberInfo> getMember(@PathVariable("member-id") Long memberId);

    @PostMapping("/users/bulk-update-score")
    ResponseDto<List<ClientResponseDto.ScoreInfo>> bulkUpdateScore(@RequestBody List<Map<String, Object>> finalScoreList);

    @PostMapping("/active-member-info-map")
    ResponseDto<Map<Long, ClientResponseDto.MemberSimpleInfo>> getActiveMemberInfoMap(@RequestBody List<Long> memberIds);

    // blocked member
    @GetMapping("/blocked-members/list")
    ResponseDto<List<ClientResponseDto.BlockedMemberInfo>> getBlockedUsers();

}
