package hello.board.member.controller;

import hello.board.member.dto.LoginRequest;
import hello.board.member.dto.MemberResponse;
import hello.board.member.entity.Member;
import hello.board.member.repository.MemberRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    public static final String LOGIN_MEMBER_ID = "LOGIN_MEMBER_ID";
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public MemberResponse login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        Member member = memberRepository.findByEmail(request.email()).orElseThrow(() -> new IllegalArgumentException("メールアドレスまたはパスワードが正しくありません。"));
        if (!passwordEncoder.matches(request.password(), member.getPassword())) throw new IllegalArgumentException("メールアドレスまたはパスワードが正しくありません。");
        session.setAttribute(LOGIN_MEMBER_ID, member.getMemberId());
        return MemberResponse.from(member);
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) { session.invalidate(); }

    @GetMapping("/me")
    public MemberResponse me(HttpSession session) {
        Long memberId = (Long) session.getAttribute(LOGIN_MEMBER_ID);
        if (memberId == null) throw new IllegalStateException("ログインしていません。");
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new IllegalStateException("会員が見つかりません。"));
        return MemberResponse.from(member);
    }
}
