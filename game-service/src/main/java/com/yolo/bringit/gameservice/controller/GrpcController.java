package com.yolo.bringit.gameservice.controller;

import com.yolo.bringit.gameservice.dto.gRpc.ObjectDetectionResponseDto;
import com.yolo.bringit.gameservice.service.gRpc.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GrpcController {
    @Autowired
    private GrpcService grpcService;

    @GetMapping("/detect-object")
    public ObjectDetectionResponseDto detectObject(@RequestParam String imagePath) {
        return grpcService.detectObject(imagePath);
    }
}