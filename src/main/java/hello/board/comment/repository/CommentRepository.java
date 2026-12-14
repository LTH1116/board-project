package hello.board.comment.repository;

import hello.board.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostPostIdOrderByCreatedAtAsc(Long postPostId);

    void deleteByPostPostId(Long postPostId);
}
