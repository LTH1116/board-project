package hello.board.comment.dto;

import hello.board.comment.entity.Comment;
import java.time.LocalDateTime;

public record CommentResponse(Long commentId, Long postId, Long memberId, String nickname, String content, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getCommentId(),
                comment.getPost().getPostId(),
                comment.getMember().getMemberId(),
                comment.getMember().getNickname(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt());
    }
}
