package com.yolo.bringit.userservice.controller;

import com.yolo.bringit.userservice.dto.ResponseDto;
import com.yolo.bringit.userservice.dto.member.MemberRequestDto;
import com.yolo.bringit.userservice.service.member.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping
public class MemberController {
    private final Environment env;
    private final MemberService memberService;

    private final ResponseDto responseDto;

    @GetMapping("/health-check")
    public String status() {
        return String.format("It's Working in User Service"
        + ", port(local.server.port)="+env.getProperty("local.server.port")
        + ", port(server.port)="+env.getProperty("server.port"));
    }

    @Operation(summary = "회원가입", description = "회원가입을 진행합니다.")
    @PostMapping("/users")
    public ResponseEntity<?> join(@RequestBody @Valid MemberRequestDto.SignUp request) {
        try {
            memberService.signUp(request);
            return responseDto.success(HttpStatus.CREATED);
        } catch (IllegalStateException e) {
            return responseDto.fail(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("signUp error", e);
            return responseDto.fail("회원가입 처리 실패", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
