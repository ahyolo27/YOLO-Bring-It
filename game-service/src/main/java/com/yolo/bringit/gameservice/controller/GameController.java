package com.yolo.bringit.gameservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/games")
public class GameController {
    private Environment env;

    @Autowired
    public GameController(Environment env) {
        this.env = env;
    }

    @GetMapping("/health-check")
    public String status() {
        return String.format("It's working in Game Service"
                + ", port(local.server.port)=" + env.getProperty("local.server.port")
                + ", port(server.port)=" + env.getProperty("server.port"));
    }

    @Operation(summary="최근에 같이 게임한 유저 조회", description = "최근에 같이 게임한 유저를 조회합니다.")
    @GetMapping("/last-game-users")
    public ResponseEntity<?> lastGameUser(@RequestHeader("X-MEMBER-UID") Long userId) {
        try {
            //List<MemberResponseDto.MemberInfoWithUid> lastGameUsers = memberService.lastGameUser(currentMember.getMemberUid());
            //return responseHandler.success(lastGameUsers);
            return null;
        } catch(Exception e) {
            //return responseHandler.fail("최근에 같이 게임한 유저를 불러오기 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR);
            return null;
        }
    }

}
