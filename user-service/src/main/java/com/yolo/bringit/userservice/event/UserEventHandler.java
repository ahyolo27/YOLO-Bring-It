package com.yolo.bringit.userservice.event;

import com.yolo.bringit.saga.YoloScoreChangedEvent;
import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.repository.member.MemberRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
@AllArgsConstructor
public class UserEventHandler {
    private final MemberRepository memberRepository;
    private KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "yolo-score-changed", groupId = "user-service-group")
    public void processYoloScoreChanged(YoloScoreChangedEvent event) {
        log.info("Received YoloScoreChangedEvent for user {}.", event.userId);

        Optional<Member> optionalMember = memberRepository.findById(event.userId);

        if (optionalMember.isPresent()) { // 멤버 존재
            Member member = optionalMember.get();

            if (event.state.equals("up")) {
                member.increaseYoloScore();
            } else if (event.state.equals("down")) {
                member.decreaseYoloScore();
            }

            memberRepository.save(member);
            log.info("Yolo score changed for user {}.", event.userId);
        } else {
            log.error("Failed to change Yolo score for user {}.", event.userId);
        }
    }
}
