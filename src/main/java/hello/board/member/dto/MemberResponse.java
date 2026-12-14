package hello.board.member.dto;

import hello.board.member.entity.Member;
import java.time.LocalDateTime;

public record MemberResponse(Long memberId, String email, String nickname, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static MemberResponse from(Member member) {

        return new MemberResponse(
                member.getMemberId(),
                member.getEmail(),
                member.getNickname(),
                member.getCreatedAt(),
                member.getUpdatedAt());
    }
}
