package com.yolo.bringit.gameservice.service.ranking;

import com.yolo.bringit.gameservice.domain.ranking.Ranking;
import com.yolo.bringit.gameservice.dto.ranking.RankingResponseDto;
import com.yolo.bringit.gameservice.repository.ranking.RankingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RankingServiceImpl implements RankingService {
    private final RankingRepository rankingRepository;
    //private final MemberRepository memberRepository;

    /*@Override
    public RankingResponseDto.GameRankingPage getRankingsByGame(Long gameCode, Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "score"));

        Page<Ranking> rankingPage = rankingRepository.findByGame_GameCodeAndMember_IsDeletedFalseOrderByScoreDesc(gameCode, Pageable.unpaged());

        List<Ranking> allRankings = rankingPage.getContent();
        List<RankingResponseDto.GameRanking> pageRankings = new ArrayList<>();

        int rank = 1;
        int count = 1;
        int prevScore = -1;
        int idx = 0;

        for (Ranking r : allRankings) {
            int score = r.getScore();
            if (score != prevScore) {
                rank = count;
            }
            if (idx >= page * size && idx < (page + 1) * size) {
                pageRankings.add(RankingResponseDto.GameRanking.builder()
                        .place(rank)
                        .nickname(r.getMember().getNickname())
                        .score(score)
                        .build());
            }
            prevScore = score;
            count++;
            idx++;
        }

        int myRank = 0;
        int myScore = member.getScore();
        prevScore = -1;
        rank = 1;
        count = 1;

        for (Ranking r : allRankings) {
            int score = r.getScore();
            if (score != prevScore) {
                rank = count;
            }
            if (r.getMember().getMemberUid().equals(member.getMemberUid())) {
                myRank = rank;
                break;
            }
            prevScore = score;
            count++;
        }

        RankingResponseDto.GameRanking myRankDto = RankingResponseDto.GameRanking.builder()
                .place(myRank)
                .nickname(member.getNickname())
                .score(myScore)
                .build();

        return RankingResponseDto.GameRankingPage.builder()
                .myRanking(myRankDto)
                .rankings(pageRankings)
                .hasNext((page + 1) * size < allRankings.size())
                .build();
    }

    @Override
    public RankingResponseDto.GameRankingPage getTotalRankings(Member member, int page, int size) {
        List<Member> allRankedMembers = memberRepository.findByIsDeletedFalseOrderByScoreDesc();

        List<RankingResponseDto.GameRanking> pageRankings = new ArrayList<>();

        int rank = 1;
        int count = 1;
        int prevScore = -1;
        int idx = 0;
        int myRank = 0;

        for (Member m : allRankedMembers) {
            int score = m.getScore();
            if (score != prevScore) {
                rank = count;
            }

            if (idx >= page * size && idx < (page + 1) * size) {
                pageRankings.add(RankingResponseDto.GameRanking.builder()
                        .place(rank)
                        .nickname(m.getNickname())
                        .score(score)
                        .build());
            }

            if (m.getMemberUid().equals(member.getMemberUid())) {
                myRank = rank;
            }

            prevScore = score;
            count++;
            idx++;
        }

        RankingResponseDto.GameRanking myRankDto = RankingResponseDto.GameRanking.builder()
                .place(myRank)
                .nickname(member.getNickname())
                .score(member.getScore())
                .build();

        return RankingResponseDto.GameRankingPage.builder()
                .myRanking(myRankDto)
                .rankings(pageRankings)
                .hasNext((page + 1) * size < allRankedMembers.size())
                .build();
    }*/
}
