package com.yolo.bringit.userservice.controller;

import com.yolo.bringit.userservice.dto.ResponseDto;
import com.yolo.bringit.userservice.dto.member.MemberRequestDto;
import com.yolo.bringit.userservice.dto.token.TokenResponseDto;
import com.yolo.bringit.userservice.service.member.MemberService;
import com.yolo.bringit.userservice.util.ErrorUtil;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController(value = "/tokens")
@RequiredArgsConstructor
public class TokenController {
    private final MemberService memberService;

    private final ErrorUtil errorUtil;
    private final ResponseDto responseDto;

    @Operation(summary = "로그인", description = "로그인을 진행합니다.")
    @PostMapping(value = "/login")
    public ResponseEntity<?> login(@RequestBody @Validated MemberRequestDto.Login memberLoginRequestDto, HttpServletResponse response, Errors errors) {
        if (errors.hasErrors()) {
            return responseDto.invalidData(errorUtil.flatErrors(errors));
        }

        try {
            TokenResponseDto.TokenInfo tokenInfo = memberService.login(memberLoginRequestDto);

            if (tokenInfo == null) {
                return responseDto.fail("login failed.", HttpStatus.BAD_REQUEST);
            }

            return responseDto.success(tokenInfo);
        } catch (Exception e) {
            log.debug("login error occurred!");
            return responseDto.fail("server error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
