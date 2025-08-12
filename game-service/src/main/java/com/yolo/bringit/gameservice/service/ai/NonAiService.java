package com.yolo.bringit.gameservice.service.ai;

import com.yolo.bringit.gameservice.dto.ai.AiResponseDto;
import org.springframework.stereotype.Service;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

@Service
public class NonAiService {
    public AiResponseDto.ColorScoreInfo calculateColorScore(Long roomId, Integer roundIdx, String imagePath, Long userId, int r, int g, int b) {
        try {
            // RGB 유효성 검사
            if (r < 0 || r > 255 || g < 0 || g > 255 || b < 0 || b > 255) {
                throw new IllegalArgumentException("RGB 값은 0~255 사이여야 합니다.");
            }

            // 파일 경로에서 이미지 로드
            File imageFile = new File(imagePath);
            if (!imageFile.exists() || !imageFile.isFile()) {
                throw new IllegalArgumentException("이미지 파일이 존재하지 않거나 유효하지 않습니다: " + imagePath);
            }
            BufferedImage image = ImageIO.read(imageFile);

            if (image == null || image.getWidth() == 0 || image.getHeight() == 0) {
                throw new IllegalArgumentException("유효하지 않은 이미지입니다.");
            }

            // 이미지 평균 RGB 계산
            int width = image.getWidth();
            int height = image.getHeight();
            double totalRed = 0, totalGreen = 0, totalBlue = 0;
            int pixelCount = width * height;

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int rgb = image.getRGB(x, y);
                    totalRed += (rgb >> 16) & 0xFF;
                    totalGreen += (rgb >> 8) & 0xFF;
                    totalBlue += rgb & 0xFF;
                }
            }

            int avgRed = (int) (totalRed / pixelCount);
            int avgGreen = (int) (totalGreen / pixelCount);
            int avgBlue = (int) (totalBlue / pixelCount);

            // 유클리드 거리 계산 (유사도 점수)
            double distance = Math.sqrt(Math.pow(r - avgRed, 2) + Math.pow(g - avgGreen, 2) + Math.pow(b - avgBlue, 2));
            double maxDistance = Math.sqrt(3 * 255 * 255); // 최대 거리
            double similarity = 100 * (1 - (distance / maxDistance)); // %로 변환


            return AiResponseDto.ColorScoreInfo.builder()
                    .userId(userId)
                    .result("PASS")
                    .colorScore(Math.round(similarity * 100.0) / 100.0) // 소수점 2자리
                    .error(null)
                    .build();
        } catch (IOException | IllegalArgumentException e) {
            return AiResponseDto.ColorScoreInfo.builder()
                    .userId(userId)
                    .result("FAIL")
                    .colorScore(0.0) // 소수점 2자리
                    .error("이미지 처리 오류: " + e.getMessage())
                    .build();
        }
    }

}