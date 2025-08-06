package com.yolo.bringit.gameservice.service.gRpc;

import com.yolo.bringit.gameservice.client.GrpcClient;
import com.yolo.bringit.gameservice.dto.gRpc.ObjectDetectionResponseDto;
import object_detect.ObjectDetect;

import org.springframework.stereotype.Service;

@Service
public class GrpcService {
    private final GrpcClient grpcClient;

    public GrpcService() {
        this.grpcClient = new GrpcClient("localhost", 50051);
    }

    public ObjectDetectionResponseDto detectObject(String imagePath) {
        ObjectDetect.DetectResponse response = grpcClient.detectObject(imagePath);
        ObjectDetectionResponseDto dto = new ObjectDetectionResponseDto();
        dto.setDetectedObjects(response.getDetectedObjectsList());
        return dto;
    }
}