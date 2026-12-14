package hello.board.post.dto;

import hello.board.post.entity.Post;
import java.time.LocalDateTime;

public record PostResponse(Long postId, String title, String content, Long memberId, String nickname, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static PostResponse from(Post post, String nickname) {

        return new PostResponse(
                post.getPostId(),
                post.getTitle(),
                post.getContent(),
                post.getMemberId(),
                nickname,
                post.getCreatedAt(),
                post.getUpdatedAt());
    }
}
