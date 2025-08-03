package com.yolo.bringit.gameservice.domain.ranking;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yolo.bringit.gameservice.domain.BaseTimeEntity;
import com.yolo.bringit.gameservice.domain.game.Game;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Comment;

@Getter
@Entity
@Table(name="ranking")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(of = "rankingUid", callSuper=false)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Ranking extends BaseTimeEntity {

    @Id
    @Column(name="ranking_uid")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rankingUid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="gameCode", nullable = false)
    private Game game;

    @Comment("회원 ID")
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Comment("점수")
    @Column(name="score", nullable = false)
    private Integer score;

}

