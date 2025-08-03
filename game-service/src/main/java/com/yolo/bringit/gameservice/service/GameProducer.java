package com.yolo.bringit.gameservice.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class GameProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public GameProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

}
