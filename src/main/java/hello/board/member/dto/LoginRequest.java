package hello.board.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Eメールは必要です。")
        @Email(message = "正しいEメール形式ではありません。")
        String email,

        @NotBlank(message = "パスワードは必要です。")
        String password
){
}
