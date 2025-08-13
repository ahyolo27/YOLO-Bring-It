/*package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.ai.AiResponseDto;
import com.yolo.bringit.gameservice.service.ai.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/bringit")
@RequiredArgsConstructor
public class BringitController {

    private final AiService aiService; // detectObject()가 있는 서비스

    @PostMapping("/detect")
    public ResponseEntity<AiResponseDto.ObjectDetectionInfo> detect(
            @RequestParam Long roomId,
            @RequestParam Integer roundIdx,
            @RequestParam("image") MultipartFile image,
            @RequestParam String targetItem,
            @RequestParam Long userId
    ) {
        // 실제 서버 저장 경로 or 임시 경로
        String imagePath;
        try {
            File tempFile = File.createTempFile("upload-", image.getOriginalFilename());
            image.transferTo(tempFile);
            imagePath = tempFile.getAbsolutePath();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AiResponseDto.ObjectDetectionInfo.builder()
                            .userId(userId)
                            .error("이미지 저장 실패: " + e.getMessage())
                            .build());
        }

        AiResponseDto.ObjectDetectionInfo result = aiService.detectObject(
                roomId, roundIdx, imagePath, userId, targetItem
        );

        return ResponseEntity.ok(result);
    }
}

 */

package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.ai.AiResponseDto;
import com.yolo.bringit.gameservice.service.ai.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/bringit")
@RequiredArgsConstructor
public class BringitController {

    private final AiService aiService;

    @PostMapping("/detect")
    public ResponseEntity<AiResponseDto.ObjectDetectionInfo> detect(
            @RequestParam Long roomId,
            @RequestParam Integer roundIdx,
            @RequestParam("image") MultipartFile image,
            @RequestParam String targetItem,
            @RequestParam Long userId
    ) {
        if (image.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(AiResponseDto.ObjectDetectionInfo.builder()
                            .userId(userId)
                            .error("이미지가 비어 있습니다")
                            .build());
        }
        try {
            AiResponseDto.ObjectDetectionInfo result = aiService.detectObject(roomId, roundIdx, image, userId, targetItem);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AiResponseDto.ObjectDetectionInfo.builder()
                            .userId(userId)
                            .error("객체 탐지 실패: " + e.getMessage())
                            .build());
        }
    }


}
