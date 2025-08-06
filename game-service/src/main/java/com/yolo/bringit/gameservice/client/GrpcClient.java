package com.yolo.bringit.gameservice.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import object_detect.ObjectDetect;
import object_detect.ObjectDetectServiceGrpc;

import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Paths;

public class GrpcClient {
    private final ManagedChannel channel;
    private final ObjectDetectServiceGrpc.ObjectDetectServiceBlockingStub objectStub;

    public GrpcClient(String host, int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.objectStub = ObjectDetectServiceGrpc.newBlockingStub(channel);
    }

    public ObjectDetect.DetectResponse detectObject(String imagePath) {
        try {
            byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
            String imageBase64 = Base64.getEncoder().encodeToString(imageBytes);
            ObjectDetect.DetectRequest request = ObjectDetect.DetectRequest.newBuilder().setImageBase64(imageBase64).build();
            return objectStub.detect(request);
        } catch (Exception e) {
            throw new RuntimeException("객체 탐지 gRPC 호출 오류: " + e.getMessage());
        }
    }

    public void shutdown() {
        channel.shutdown();
    }
}