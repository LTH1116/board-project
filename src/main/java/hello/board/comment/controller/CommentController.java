package hello.board.comment.controller;

import hello.board.comment.dto.*;
import hello.board.comment.service.CommentService;
import hello.board.member.controller.AuthController;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> create(@Valid @RequestBody CommentCreateRequest request, HttpSession session) {

        return ResponseEntity.ok(commentService.create(request, (Long) session.getAttribute(AuthController.LOGIN_MEMBER_ID))); }

    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> findById(@PathVariable Long commentId) {

        return ResponseEntity.ok(commentService.findById(commentId)); }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponse>> findByPostId(@PathVariable Long postId) {

        return ResponseEntity.ok(commentService.findByPostId(postId)); }

    @PatchMapping("/{commentId}")
    public ResponseEntity<CommentResponse> update(@PathVariable Long commentId, @Valid @RequestBody CommentUpdateRequest request, HttpSession session) {

        return ResponseEntity.ok(commentService.update(commentId, request, (Long) session.getAttribute(AuthController.LOGIN_MEMBER_ID))); }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable Long commentId, HttpSession session) { commentService.delete(commentId, (Long) session.getAttribute(AuthController.LOGIN_MEMBER_ID));

        return ResponseEntity.noContent().build(); }
}
