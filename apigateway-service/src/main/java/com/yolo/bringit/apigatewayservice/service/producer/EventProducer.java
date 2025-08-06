package com.yolo.bringit.apigatewayservice.service.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;


}
