package com.yolo.bringit.userservice.service.member;

import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.dto.member.MemberRequestDto;
import com.yolo.bringit.userservice.dto.member.MemberResponseDto;
import com.yolo.bringit.userservice.dto.token.TokenResponseDto;
import com.yolo.bringit.userservice.enums.Authority;
import com.yolo.bringit.userservice.repository.member.MemberRepository;
import com.yolo.bringit.userservice.repository.token.VerificationTokenRepository;
import com.yolo.bringit.userservice.security.provider.TokenProvider;
import com.yolo.bringit.userservice.service.achievement.AchievementService;
import com.yolo.bringit.userservice.service.day.DayService;
import com.yolo.bringit.userservice.service.token.RefreshTokenService;
import com.yolo.bringit.userservice.util.EmailUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final RefreshTokenService refreshTokenService;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final TokenProvider tokenProvider;

    private final EmailUtil emailUtil;
    private final VerificationTokenRepository verificationTokenRepository;
    private final DayService dayService;
    private final AchievementService achievementService;

    @Transactional
    @Override
    public void signUp(MemberRequestDto.SignUp request) {
        boolean isVerified = verificationTokenRepository.existsByEmailAndUsedTrue(request.getEmail());
        if (!isVerified) {
            throw new IllegalArgumentException("이메일 인증이 완료되지 않았습니다.");
        }

        if (memberRepository.existsByNickname(request.getNickname())) {
            throw new IllegalArgumentException("중복된 닉네임입니다.");
        }

        Member newMember = Member.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname())
                .name(request.getName())
                .intro(request.getIntro())
                .xp(0)
                .coin(0)
                .usedCoin(0)
                .yoloScore(0)
                .score(0)
                .playCnt(0)
                .firstWinCnt(0)
                .secondWinCnt(0)
                .thirdWinCnt(0)
                .isDeleted(false)
                .roles(Collections.singletonList(Authority.ROLE_USER.name()))
                .build();
        memberRepository.save(newMember);
    }

    @Override
    @Transactional
    public Optional<Member> getMemberById(Long memberId) {
        return memberRepository.findByMemberUid(memberId);
    }

    @Override
    @Transactional
    public void withdraw(Long memberId) {
        Member member = memberRepository.findByMemberUid(memberId)
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        member.setIsDeleted(true);
    }

    @Override
    @Transactional
    public Member getByCredentials(final String email, final String password) {
        final Member member = memberRepository.findByEmail(email).orElse(null);

        if (member != null && passwordEncoder.matches(password, member.getPassword())) {
            return member;
        } else {
            return member;
        }

        //return null;
    }

    @Override
    @Transactional
    public TokenResponseDto.TokenInfo login(MemberRequestDto.Login memberLoginRequestDto) {
        Member member = getByCredentials(memberLoginRequestDto.getEmail(), memberLoginRequestDto.getPassword());

        if (member == null) {
            return null;
        }

        System.out.println("토큰 시작");

        UsernamePasswordAuthenticationToken authenticationToken = memberLoginRequestDto.toAuthentication();
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken); // 실제 검증
        TokenResponseDto.TokenInfo tokenInfo = tokenProvider.generateTokens(authentication);

        tokenInfo.setMemberInfo(MemberResponseDto.MemberInfo.builder()
                .memberUid(member.getMemberUid())
                .name(member.getName())
                .email(member.getEmail())
                .nickname(member.getNickname())
                .intro(member.getIntro())
                .build());

        refreshTokenService.writeTokenInfo(member.getEmail(), tokenInfo.getAccessToken(), tokenInfo.getRefreshToken());
        dayService.checkAttendance(member);
        achievementService.checkTotalAttendanceAchievements(member);
        achievementService.checkConsecutiveAttendanceAchievements(member);

        return tokenInfo;
    }

    public Member updateByMemberUid(Long memberId, MemberRequestDto.UpdateMemberRequestDto newMember) throws Exception {
        return memberRepository.findByMemberUid(memberId)
                .map(member -> {
                    if (newMember.getPassword() != null && !passwordEncoder.matches(newMember.getPassword(), member.getPassword())) {
                        throw new IllegalArgumentException("기존 비밀번호가 일치하지 않습니다.");
                    }
                    if(!member.getNickname().equals(newMember.getNickname())) {
                        if (memberRepository.existsByNickname(newMember.getNickname())) {
                            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
                        }
                        if (!member.canChangeNickname()) {
                            long daysLeft = member.daysUntilNicknameChangeAvailable();
                            throw new IllegalArgumentException("닉네임은 14일에 한 번만 변경할 수 있습니다. " + daysLeft + "일 후에 다시 시도해주세요.");
                        }
                        member.changeNickname(newMember.getNickname());
                    }
                    if(!member.getName().equals(newMember.getName())) {
                        member.changeName(newMember.getName());
                    }
                    if (newMember.getPassword() != null && newMember.getNewpassword() != null && !newMember.getNewpassword().isBlank()) {
                        member.changePassword(
                                passwordEncoder.encode(newMember.getNewpassword())
                                //newMember.getNewpassword()
                        );
                    }
                    return memberRepository.save(member);
                })
                .orElseThrow(() -> new Exception("회원 정보를 불러올 수 없습니다: "));
    }

    @Override
    @Transactional
    public List<MemberResponseDto.ScoreInfo> bulkUpdateScore(List<Map<String, Object>> scoreList) {

        List<MemberResponseDto.ScoreInfo> result = new ArrayList<>();
        for (Map<String, Object> map : scoreList) {

            Object raw = map.get("userId");
            if (!(raw instanceof Number)) {
                throw new IllegalArgumentException("userId가 숫자가 아닙니다: " + raw);
            }
            Long userId = ((Number) raw).longValue();

            Member member = memberRepository.findById(userId)
                    .orElseThrow(() -> new NoSuchElementException("해당 유저를 찾을 수 없습니다: " + userId));


            // 점수 증가 및 등수 count
            int finalScore = Optional.ofNullable(map.get("finalScore"))
                    .map(val -> (int) val)
                    .orElse(0);

            int finalXp = Optional.ofNullable(map.get("finalXp"))
                    .map(val -> (int) val)
                    .orElse(0);

            int finalCoin = Optional.ofNullable(map.get("finalCoin"))
                    .map(val -> (int) val)
                    .orElse(0);

            int currentRank = Optional.ofNullable(map.get("currentRank"))
                    .map(val -> (int) val)
                    .orElse(0);

            int totalScore = Optional.ofNullable(map.get("totalScore"))
                    .map(val -> (int) val)
                    .orElse(0);

            member.addScore(finalScore);
            if (currentRank == 1) member.increaseFirstWinCount();
            else if (currentRank == 2) member.increaseSecondWinCount();
            else if (currentRank == 3) member.increaseThirdWinCount();
            member.addCoin(finalCoin);
            member.addXp(finalXp);
            member.increasePlayCount();

            result.add(MemberResponseDto.ScoreInfo.builder()
                            .rank(currentRank)
                            .userId(member.getMemberUid())
                            .totalScore(totalScore)
                            .playCnt(member.getPlayCnt())
                            .firstWinCnt(member.getFirstWinCnt())
                            .secondWinCnt(member.getSecondWinCnt())
                            .thirdWinCnt(member.getThirdWinCnt())
                            .nickname(member.getNickname())
                            .build());
        }

        return result;
    }

    @Override
    @Transactional
    public Optional<Member> getMemberByEmailAndName(String email, String name) {
        return memberRepository.findByEmailAndName(email, name);
    }

    @Override
    public List<MemberResponseDto.MemberInfoWithUid> searchMemberByNickname(String keyword) {
        List<Member> members = memberRepository.findByNicknameContaining(keyword);

        return members.stream()
                .map(m -> new MemberResponseDto.MemberInfoWithUid(
                        m.getMemberUid(),
                        m.getName(),
                        m.getEmail(),
                        m.getNickname(),
                        m.getIntro()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public Map<Long, MemberResponseDto.MemberSimpleInfo> getActiveMemberInfoMap(List<Long> memberIds) {
        List<Member> members = memberRepository.findByMemberUidInAndIsDeletedFalse(memberIds);

        return members.stream()
                .collect(Collectors.toMap(
                        Member::getMemberUid,
                        m -> MemberResponseDto.MemberSimpleInfo.builder()
                                .email(m.getEmail())
                                .name(m.getName())
                                .intro(m.getIntro())
                                .memberUid(m.getMemberUid())
                                .nickname(m.getNickname())
                                .isDeleted(m.getIsDeleted())
                                .build()
                ));
    }
}
