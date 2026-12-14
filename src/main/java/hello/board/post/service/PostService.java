package hello.board.post.service;

import hello.board.comment.repository.CommentRepository;
import hello.board.global.exception.*;
import hello.board.member.entity.Member;
import hello.board.member.repository.MemberRepository;
import hello.board.post.dto.*;
import hello.board.post.entity.Post;
import hello.board.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;

    private Member currentMember(Long memberId) {
        if (memberId == null) throw new IllegalStateException("ログインしていません。");
        return memberRepository.findById(memberId).orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }

    @Transactional
    public PostResponse create(PostCreateRequest request, Long memberId) {
        Member member = currentMember(memberId);
        Post post = postRepository.save(new Post(request.title(), request.content(), member.getMemberId()));
        return PostResponse.from(post, member.getNickname());
    }

    public List<PostListResponse> findAll() {
        return postRepository.findAll().stream().map(p -> {
            String nickname = memberRepository.findById(p.getMemberId()).map(Member::getNickname).orElse("退会した会員");
            return PostListResponse.from(p, nickname);
        }).toList();
    }

    public PostResponse findById(Long postId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        String nickname = memberRepository.findById(post.getMemberId()).map(Member::getNickname).orElse("退会した会員");
        return PostResponse.from(post, nickname);
    }

    private Post ownedPost(Long postId, Long memberId) {
        Post post = postRepository.findById(postId).orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        if (!post.getMemberId().equals(memberId)) throw new IllegalStateException("自分の投稿だけ修正・削除できます。");
        return post;
    }

    @Transactional
    public PostResponse update(Long postId, PostUpdateRequest request, Long memberId) {
        Post post = ownedPost(postId, memberId);
        post.update(request.title(), request.content());
        String nickname = memberRepository.findById(post.getMemberId()).map(Member::getNickname).orElse("退会した会員");
        return PostResponse.from(post, nickname);
    }

    @Transactional
    public void delete(Long postId, Long memberId) {
        Post post = ownedPost(postId, memberId);

        commentRepository.deleteByPostPostId(postId);

        postRepository.delete(post);
    }
}
