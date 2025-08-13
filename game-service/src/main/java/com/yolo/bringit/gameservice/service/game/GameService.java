package com.yolo.bringit.gameservice.service.game;

import java.util.Map;

public interface GameService {
    Map<String, String> getKeyword(Long gameCode);
    Map<String, String> getRGB();
}
