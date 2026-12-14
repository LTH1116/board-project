package hello.board.post.dto;

import hello.board.post.entity.Post;
import java.time.LocalDateTime;

public record PostListResponse(Long postId, String title, Long memberId, String nickname, LocalDateTime createdAt) {

    public static PostListResponse from(Post post, String nickname) {

        return new PostListResponse(
                post.getPostId(),
                post.getTitle(),
                post.getMemberId(),
                nickname,
                post.getCreatedAt());
    }
}
