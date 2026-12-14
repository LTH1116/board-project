package hello.board.comment.service;

import hello.board.comment.dto.*;
import hello.board.comment.entity.Comment;
import hello.board.comment.repository.CommentRepository;
import hello.board.global.exception.*;
import hello.board.member.entity.Member;
import hello.board.member.repository.MemberRepository;
import hello.board.post.entity.Post;
import hello.board.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public CommentResponse create(CommentCreateRequest request, Long memberId) {
        if (memberId == null) throw new IllegalStateException("ログインしていません。");
        Post post = postRepository.findById(request.postId()).orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
        return CommentResponse.from(commentRepository.save(new Comment(post, member, request.content())));
    }

    public CommentResponse findById(Long commentId) {
        return CommentResponse.from(commentRepository.findById(commentId).orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND)));
    }

    public List<CommentResponse> findByPostId(Long postId) {
        if (!postRepository.existsById(postId)) throw new BusinessException(ErrorCode.POST_NOT_FOUND);
        return commentRepository.findByPostPostIdOrderByCreatedAtAsc(postId).stream().map(CommentResponse::from).toList();
    }

    private Comment ownedComment(Long commentId, Long memberId) {
        if (memberId == null) throw new IllegalStateException("ログインしていません。");
        Comment comment = commentRepository.findById(commentId).orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getMember().getMemberId().equals(memberId)) throw new IllegalStateException("自分のコメントだけ修正・削除できます。");
        return comment;
    }

    @Transactional
    public CommentResponse update(Long commentId, CommentUpdateRequest request, Long memberId) {
        Comment comment = ownedComment(commentId, memberId);
        comment.update(request.content());
        return CommentResponse.from(comment);
    }

    @Transactional
    public void delete(Long commentId, Long memberId) { commentRepository.delete(ownedComment(commentId, memberId)); }
}
