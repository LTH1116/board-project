package hello.board.member.dto;

import jakarta.validation.constraints.Size;

public record MemberUpdateRequest(
        @Size(min = 8, max = 50, message = "パスワードは8桁以上50桁以下です。")
        String password,

        @Size(max = 50, message = "ニックネームは50桁以下です。")
        String nickname
){
}
