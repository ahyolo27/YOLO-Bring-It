package com.yolo.bringit.gameservice.service.game;

import com.yolo.bringit.gameservice.client.UserServiceClient;
import com.yolo.bringit.gameservice.domain.game.InGameScore;
import com.yolo.bringit.gameservice.domain.room.Room;
import com.yolo.bringit.gameservice.dto.ResponseDto;
import com.yolo.bringit.gameservice.dto.client.ClientRequestDto;
import com.yolo.bringit.gameservice.dto.client.ClientResponseDto;
import com.yolo.bringit.gameservice.dto.inGameScore.InGameScoreResponseDto;
import com.yolo.bringit.gameservice.repository.game.InGameScoreRepository;
import com.yolo.bringit.gameservice.repository.room.RoomMemberRepository;
import com.yolo.bringit.gameservice.repository.room.RoomRepository;
import com.yolo.bringit.gameservice.service.producer.EventProducer;
import com.yolo.bringit.saga.YoloScoreChangedEvent;
import com.yolo.bringit.userservice.domain.member.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InGameScoreServiceImpl implements InGameScoreService {
    private final InGameScoreRepository ingameScoreRepository;
    private final RoomRepository roomRepository;

    private final EventProducer eventProducer;
    private final UserServiceClient userServiceClient;
    //private final MemberRepository  memberRepository;
    //private final RankingRepository rankingRepository;
    private final RoomMemberRepository roomMemberRepository;

    @Override
    public List<InGameScoreResponseDto.FinalResult> saveScore(Long gameCode, Long roomId, Long memberId, int score)  {
        Room room = roomRepository.findByRoomUidAndIsJoinableFalse(roomId)
                .orElseThrow(() -> new IllegalArgumentException("해당 방이 존재하지 않습니다."));

        String key = "room:" + roomId + ":member:" + memberId;
        InGameScore inGameScore = ingameScoreRepository.findById(key).orElse(
                InGameScore.builder()
                        .key(key)
                        .roomId(roomId)
                        .memberId(memberId)
                        .gameScores(new HashMap<>())
                        .totalScore(0)
                        .build()
        );

        Map<Long, Integer> gameScores = inGameScore.getGameScores();
        int currentGameScore = gameScores.getOrDefault(gameCode, 0);
        int newGameScore = currentGameScore + score;
        gameScores.put(gameCode, newGameScore);
        int newTotalScore = gameScores.values().stream().mapToInt(Integer::intValue).sum();

        inGameScore.changeGameScores(gameScores);
        inGameScore.changeTotalScore(newTotalScore);

        ingameScoreRepository.save(inGameScore);

        List<InGameScore> livescores = getAllScoresByRoomId(roomId);
        livescores.sort((a, b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()));

        List<InGameScoreResponseDto.FinalResult> result = new ArrayList<>();
        int prevScore = -1;
        int currentRank = 0;

        for (int i = 0; i < livescores.size(); i++) {
            InGameScore livescore = livescores.get(i);
            int totalScore = livescore.getTotalScore();

            if (totalScore != prevScore) {
                currentRank = i + 1;
            }
            prevScore = totalScore;

            /*Member member = memberRepository.findById(livescore.getMemberId())
                    .orElseThrow(() -> new IllegalArgumentException("유저 없음"));*/

            ResponseDto<ClientResponseDto.MemberInfo> response = userServiceClient.getMember(memberId);
            ClientResponseDto.MemberInfo memberInfo = response.getData();
           // todo 에러가 났을 경우 처리 -> circuit breaker

            // 결과 리스트에 추가
            result.add(InGameScoreResponseDto.FinalResult.builder()
                    .memberId(memberInfo.getMemberUid())
                    .nickname(memberInfo.getNickname())
                    .rank(currentRank)
                    .totalScore(totalScore)
                    .build());
        }

        return result;
    }

    @Transactional
    @Override
    public List<InGameScoreResponseDto.FinalResult> saveFinalScore(Long userId, Long roomId) {
        Room room = roomRepository.findByRoomUidAndIsJoinableFalse(roomId)
                .orElseThrow(() -> new IllegalArgumentException("해당 방이 존재하지 않습니다."));

        if ("custom".equalsIgnoreCase(room.getRoomType())) {
            log.info("사용자 설정 방이므로 최종 점수를 저장하지 않습니다.");
            return Collections.emptyList();
        }

        List<InGameScore> scores = getAllScoresByRoomId(roomId);
        scores.sort((a, b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()));

        int prevScore = -1;
        int currentRank = 0;

        boolean isCurrentMemberUpdated = false;
        Member updatedCurrentMember = null;

        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++) {
            InGameScore score = scores.get(i);
            int totalScore = score.getTotalScore();

            if (totalScore != prevScore) {
                currentRank = i + 1;
            }
            prevScore = totalScore;

            int finalScore = getScoreByRank(currentRank);
            int finalXp = getXpByRank(currentRank);
            int finalCoin = getCoinByRank(currentRank);

            HashMap<String, Object> finalScoreMap = new HashMap<>();

            finalScoreMap.put("userId", score.getMemberId());
            finalScoreMap.put("finalScore", finalScore);
            finalScoreMap.put("finalXp", finalXp);
            finalScoreMap.put("finalCoin", finalCoin);
            finalScoreMap.put("currentRank", currentRank);
            finalScoreMap.put("totalScore", totalScore);

            if (score.getMemberId().equals(userId)) {
                isCurrentMemberUpdated = true;
            }
        }

        // feign api call
        List<ClientResponseDto.ScoreInfo> scoreInfos = userServiceClient.bulkUpdateScore(list).getData();

        if (isCurrentMemberUpdated) { // current member가 업데이트 됨
            ClientResponseDto.ScoreInfo currentMemberScoreInfo = scoreInfos.stream().filter(i -> i.getUserId().equals(userId)).findFirst().get();

            // 업적: 30회 플레이
            if (currentMemberScoreInfo.getPlayCnt() == 30) {

            }
        }

        List<InGameScoreResponseDto.FinalResult> result = scoreInfos.stream().map(s -> InGameScoreResponseDto.FinalResult.builder()
                        .memberId(s.getUserId())
                        .totalScore(s.getTotalScore())
                        .nickname(s.getNickname())
                        .rank(s.getRank())
                        .build()).collect(Collectors.toList());

        deleteRoomScores(roomId);
        return result;
    }

    private List<InGameScore> getAllScoresByRoomId(Long roomId) {
        List<InGameScore> result = new ArrayList<>();
        Iterable<InGameScore> all = ingameScoreRepository.findAll();

        for (InGameScore score : all) {
            if (score.getKey().startsWith("room:" + roomId + ":")) {
                result.add(score);
            }
        }

        return result;
    }


    private int getScoreByRank(int rank) {
        return switch (rank) {
            case 1 -> 20;
            case 2 -> 15;
            case 3 -> 10;
            default -> 0;
        };
    }

    private int getXpByRank(int rank) {
        return switch (rank) {
            case 1 -> 20;
            case 2 -> 15;
            case 3 -> 10;
            default -> 0;
        };
    }

    private int getCoinByRank(int rank) {
        return switch (rank) {
            case 1 -> 400;
            case 2 -> 300;
            case 3 -> 200;
            default -> 100;
        };
    }

    private void deleteRoomScores(Long roomId) {
        Iterable<InGameScore> all = ingameScoreRepository.findAll();
        List<String> toDelete = new ArrayList<>();

        for (InGameScore score : all) {
            if (score.getKey().startsWith("room:" + roomId + ":")) {
                toDelete.add(score.getKey());
            }
        }

        ingameScoreRepository.deleteAllById(toDelete);
    }

    @Override
    public void saveYoloUp(Long roomId, Long memberId) {
        boolean exists = roomMemberRepository.existsByRoom_RoomUidAndUserId(roomId, memberId);
        if (!exists) {
            throw new IllegalArgumentException("해당 방에 참가한 유저가 아닙니다.");
        }

        YoloScoreChangedEvent event = YoloScoreChangedEvent.builder()
                .userId(memberId)
                .state("up")
                .build();

        // 이벤트 발행
        eventProducer.publishYoloScoreChange(event);

/*        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        member.increaseYoloScore();
        memberRepository.save(member);*/
    }

    @Override
    public void saveYoloDown(Long roomId, Long memberId) {
        boolean exists = roomMemberRepository.existsByRoom_RoomUidAndUserId(roomId, memberId);
        if (!exists) {
            throw new IllegalArgumentException("해당 방에 참가한 유저가 아닙니다.");
        }

        YoloScoreChangedEvent event = YoloScoreChangedEvent.builder()
                .userId(memberId)
                .state("down")
                .build();

        // 이벤트 발행
        eventProducer.publishYoloScoreChange(event);

        /*Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        member.decreaseYoloScore();
        memberRepository.save(member);*/
    }
}
