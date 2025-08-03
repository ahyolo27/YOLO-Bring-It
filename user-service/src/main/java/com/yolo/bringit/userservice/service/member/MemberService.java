package com.yolo.bringit.userservice.service.member;

import com.yolo.bringit.userservice.domain.member.Member;
import com.yolo.bringit.userservice.dto.member.MemberRequestDto;
import com.yolo.bringit.userservice.dto.token.TokenResponseDto;

import java.util.Optional;

public interface MemberService {
    void signUp(MemberRequestDto.SignUp request);
    void withdraw(Long memberId);
    Optional<Member> getMemberById(Long memberId);
    Member getByCredentials(final String email, final String password);
    TokenResponseDto.TokenInfo login(MemberRequestDto.Login LoginDto);
    Optional<Member> getMemberByEmailAndName(String email, String name);
    //    public void encodeExistingPasswords();
    Member updateByMemberUid(Long memberId, MemberRequestDto.UpdateMemberRequestDto newMember) throws Exception;
}
