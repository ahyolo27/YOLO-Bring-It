package com.yolo.bringit.gameservice.service.game;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    public Map<String, String> getKeyword(Long gameCode) {
        List<Map<String, String>> list = switch (gameCode.toString()) {
            case "1" -> BringItItems;
            case "2" -> FaceItItems;
            case "4" -> DrawItItems;
            // TODO : 게임 확장 시 추가 필요
            default -> throw new IllegalArgumentException("해당 게임이 존재하지 않습니다.");
        };

        int randomIdx = ThreadLocalRandom.current().nextInt(list.size());
        return list.get(randomIdx);
    }

    public Map<String, String> getRGB() {
        int r = ThreadLocalRandom.current().nextInt(256);
        int g = ThreadLocalRandom.current().nextInt(256);
        int b = ThreadLocalRandom.current().nextInt(256);

        return Map.of("r", String.valueOf(r), "g", String.valueOf(g), "b", String.valueOf(b));
    }

    private static final List<Map<String, String>> BringItItems = List.of(
            Map.of("en", "umbrella", "ko", "우산"),
            Map.of("en", "backpack", "ko", "가방"),
            Map.of("en", "bottle", "ko", "병"),
            Map.of("en", "cup", "ko", "컵"),
            Map.of("en", "fork", "ko", "포크"),
            Map.of("en", "spoon", "ko", "숟가락"),
            Map.of("en", "bowl", "ko", "사발"),
            Map.of("en", "chair", "ko", "의자"),
            Map.of("en", "potted plant", "ko", "화분"),
            Map.of("en", "mouse", "ko", "마우스"),
            Map.of("en", "remote", "ko", "리모컨"),
            Map.of("en", "keyboard", "ko", "키보드"),
            Map.of("en", "cell phone", "ko", "핸드폰"),
            Map.of("en", "book", "ko", "책"),
            Map.of("en", "clock", "ko", "시계"),
            Map.of("en", "vase", "ko", "꽃병"),
            Map.of("en", "scissors", "ko", "가위"),
            Map.of("en", "teddy bear", "ko", "곰인형"),
            Map.of("en", "hair drier", "ko", "헤어드라이어"),
            Map.of("en", "toothbrush", "ko", "칫솔")
    );

    private static final List<Map<String, String>> FaceItItems = List.of(
            Map.of("en", "angry", "ko", "분노"),
            Map.of("en", "disgust", "ko", "역겨움"),
            Map.of("en", "fear", "ko", "두려움"),
            Map.of("en", "happy", "ko", "행복"),
            Map.of("en", "sad", "ko", "슬픔"),
            Map.of("en", "surprise", "ko", "놀라운"),
            Map.of("en", "neutral", "ko", "평상시(무표정)")
    );

    private static final List<Map<String, String>> DrawItItems = List.of(
            Map.of("en", "dog", "ko", "개"),
            Map.of("en", "butterfly", "ko", "나비"),
            Map.of("en", "person", "ko", "사람"),
            Map.of("en", "flower", "ko", "꽃"),
            Map.of("en", "snail", "ko", "달팽이")
    );
}