package hello.board.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberCreateRequest(
        @NotBlank(message = "Eメールは必要です。")
        @Email(message = "正しいEメール形式ではありません。")
        String email,

        @NotBlank(message = "パスワードは必要です。")
        @Size(min = 8, max = 50, message = "パスワードは8桁以上50桁以下です。")
        String password,

        @NotBlank(message = "ニックネームは必要です。")
        @Size(max = 50, message = "ニックネームは50桁以下です。")
        String nickname
) {}
