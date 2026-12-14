package hello.board.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentCreateRequest(
        @NotNull(message = "ポストIDは必要です。")
        Long postId,

        @NotBlank(message = "コメント内容は必要です。")
        @Size(max = 1000, message = "コメントは1000桁以下で入力してください。")
        String content
) {
}
