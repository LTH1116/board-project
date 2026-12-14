package hello.board.post.controller;

import hello.board.member.controller.AuthController;
import hello.board.post.dto.*;
import hello.board.post.service.PostService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(@Valid @RequestBody PostCreateRequest request, HttpSession session) {
        return postService.create(request, (Long) session.getAttribute(AuthController.LOGIN_MEMBER_ID));
    }

    @GetMapping public List<PostListResponse> findAll() { return postService.findAll(); }
    @GetMapping("/{postId}") public PostResponse findById(@PathVariable Long postId) { return postService.findById(postId); }

    @PatchMapping("/{postId}")
    public PostResponse update(@PathVariable Long postId, @Valid @RequestBody PostUpdateRequest request, HttpSession session) {
        return postService.update(postId, request, (Long) session.getAttribute(AuthController.LOGIN_MEMBER_ID));
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long postId, HttpSession session) {
        postService.delete(postId, (Long) session.getAttribute(AuthController.LOGIN_MEMBER_ID));
    }
}
