package com.yolo.bringit.gameservice.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import object_detect.ObjectDetection;
import object_detect.ObjectDetectServiceGrpc;
import face_analysis.FaceAnalysis;
import face_analysis.FaceAnalysisServiceGrpc;
import org.springframework.stereotype.Component; // 추가
import picture_similar.PictureSimilar;
import picture_similar.PictureSimilarServiceGrpc;
import voice_grade.VoiceGrade;
import voice_grade.VoiceGradeServiceGrpc;
import org.springframework.beans.factory.annotation.Value;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

@Component // 추가
public class AiClient {
    private final ManagedChannel channel;
    private final ObjectDetectServiceGrpc.ObjectDetectServiceBlockingStub objectStub;
    private final FaceAnalysisServiceGrpc.FaceAnalysisServiceBlockingStub faceStub;
    private final PictureSimilarServiceGrpc.PictureSimilarServiceBlockingStub pictureStub;
    private final VoiceGradeServiceGrpc.VoiceGradeServiceBlockingStub voiceStub;

    public AiClient(
            @Value("${grpc.host}") String grpcHost,
            @Value("${grpc.port}") int grpcPort) {
        this.channel = ManagedChannelBuilder.forAddress(grpcHost, grpcPort)
                .usePlaintext()
                .build();
        this.objectStub = ObjectDetectServiceGrpc.newBlockingStub(channel);
        this.faceStub = FaceAnalysisServiceGrpc.newBlockingStub(channel);
        this.pictureStub = PictureSimilarServiceGrpc.newBlockingStub(channel);
        this.voiceStub = VoiceGradeServiceGrpc.newBlockingStub(channel);
    }

    public ObjectDetection.DetectResponse detectObject(String imagePath, int userId, String targetItem) {
        try {
            byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
            String imageBase64 = Base64.getEncoder().encodeToString(imageBytes);
            ObjectDetection.DetectRequest request = ObjectDetection.DetectRequest.newBuilder()
                    .setImageBase64(imageBase64)
                    .setUserId(userId)
                    .setTargetItem(targetItem)
                    .build();
            return objectStub.detect(request);
        } catch (io.grpc.StatusRuntimeException e) {
            throw new RuntimeException("gRPC 호출 오류 (Object Detection): " + e.getStatus().getDescription(), e);
        } catch (Exception e) {
            throw new RuntimeException("객체 탐지 오류: " + e.getMessage(), e);
        }
    }

    public FaceAnalysis.AnalyzeEmotionResponse analyzeFaceEmotion(String imagePath, int userId, String doEmotion) {
        try {
            byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
            String imageBase64 = Base64.getEncoder().encodeToString(imageBytes);
            FaceAnalysis.AnalyzeEmotionRequest request = FaceAnalysis.AnalyzeEmotionRequest.newBuilder()
                    .setImageBase64(imageBase64)
                    .setUserId(userId)
                    .setDoEmotion(doEmotion)
                    .build();
            return faceStub.analyzeEmotion(request);
        } catch (io.grpc.StatusRuntimeException e) {
            throw new RuntimeException("gRPC 호출 오류 (Face Analysis): " + e.getStatus().getDescription(), e);
        } catch (Exception e) {
            throw new RuntimeException("감정 분석 오류: " + e.getMessage(), e);
        }
    }

    public PictureSimilar.CheckSimilarityResponse checkSimilarity(String imagePath, int userId, String targetPicture) {
        try {
            byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
            String imageBase64 = Base64.getEncoder().encodeToString(imageBytes);
            PictureSimilar.CheckSimilarityRequest request = PictureSimilar.CheckSimilarityRequest.newBuilder()
                    .setImageBase64(imageBase64)
                    .setUserId(userId)
                    .setTargetPicture(targetPicture)
                    .build();
            return pictureStub.checkSimilarity(request);
        } catch (io.grpc.StatusRuntimeException e) {
            throw new RuntimeException("gRPC 호출 오류 (Picture Similar): " + e.getStatus().getDescription(), e);
        } catch (Exception e) {
            throw new RuntimeException("그림 유사도 분석 오류: " + e.getMessage(), e);
        }
    }

    public VoiceGrade.CheckSimilarityResponse checkVoiceSimilarity(String targetAudioPath, String userAudioPath, int userId, String language) {
        try {
            byte[] targetAudioBytes = Files.readAllBytes(Paths.get(targetAudioPath));
            byte[] userAudioBytes = Files.readAllBytes(Paths.get(userAudioPath));
            String targetAudioBase64 = Base64.getEncoder().encodeToString(targetAudioBytes);
            String userAudioBase64 = Base64.getEncoder().encodeToString(userAudioBytes);
            VoiceGrade.CheckSimilarityRequest request = VoiceGrade.CheckSimilarityRequest.newBuilder()
                    .setTargetAudioBase64(targetAudioBase64)
                    .setUserAudioBase64(userAudioBase64)
                    .setUserId(userId)
                    .setLanguage(language)
                    .build();
            return voiceStub.checkSimilarity(request);
        } catch (io.grpc.StatusRuntimeException e) {
            throw new RuntimeException("gRPC 호출 오류 (Voice Similarity): " + e.getStatus().getDescription(), e);
        } catch (Exception e) {
            throw new RuntimeException("음성 유사도 분석 오류: " + e.getMessage(), e);
        }
    }


    public void shutdown() {
        channel.shutdown();
    }
}