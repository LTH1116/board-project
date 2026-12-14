package hello.board.member.controller;


import hello.board.member.dto.MemberCreateRequest;
import hello.board.member.dto.MemberResponse;
import hello.board.member.dto.MemberUpdateRequest;
import hello.board.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    public ResponseEntity<MemberResponse> create(
            @Valid @RequestBody MemberCreateRequest request
    ) {
        MemberResponse response = memberService.create(request);

        return ResponseEntity
                .created(URI.create("/api/members/" + response.memberId()))
                .body(response);
    }

    @GetMapping("/{memberId}")
    public ResponseEntity<MemberResponse> findById(
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(
                memberService.findById(memberId)
        );
    }

    @PatchMapping("/{memberId}")
    public ResponseEntity<MemberResponse> update(
            @PathVariable Long memberId,
            @Valid @RequestBody MemberUpdateRequest request
    ) {
        return ResponseEntity.ok(
                memberService.update(memberId, request)
        );
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long memberId
    ) {
        memberService.delete(memberId);

        return ResponseEntity.noContent().build();
    }
}