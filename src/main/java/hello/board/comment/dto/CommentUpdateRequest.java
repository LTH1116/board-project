package hello.board.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentUpdateRequest (

        @NotBlank(message = "コメント内容は必要です。")
        @Size(max = 1000, message = "コメントは1000桁以下で入力してください。")
        String content
){
}
