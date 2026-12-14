package hello.board.member.service;

import hello.board.global.exception.BusinessException;
import hello.board.global.exception.ErrorCode;
import hello.board.member.dto.*;
import hello.board.member.entity.Member;
import hello.board.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public MemberResponse create(MemberCreateRequest request) {
        Member member = new Member(request.email(), passwordEncoder.encode(request.password()), request.nickname());
        return MemberResponse.from(memberRepository.save(member));
    }

    public MemberResponse findById(Long memberId) {
        return MemberResponse.from(memberRepository.findById(memberId).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND)));
    }

    @Transactional
    public MemberResponse update(Long memberId, MemberUpdateRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        member.update(request.password() == null ? null : passwordEncoder.encode(request.password()), request.nickname());
        return MemberResponse.from(member);
    }

    @Transactional
    public void delete(Long memberId) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        memberRepository.delete(member);
    }
}
