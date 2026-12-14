package hello.board;

import hello.board.comment.dto.CommentCreateRequest;
import hello.board.comment.dto.CommentUpdateRequest;
import hello.board.comment.service.CommentService;
import hello.board.comment.repository.CommentRepository;
import hello.board.global.exception.BusinessException;
import hello.board.global.exception.ErrorCode;
import hello.board.member.controller.AuthController;
import hello.board.member.dto.LoginRequest;
import hello.board.member.dto.MemberCreateRequest;
import hello.board.member.dto.MemberUpdateRequest;
import hello.board.member.service.MemberService;
import hello.board.member.repository.MemberRepository;
import hello.board.post.dto.PostCreateRequest;
import hello.board.post.dto.PostUpdateRequest;
import hello.board.post.service.PostService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mock.web.MockHttpSession;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BoardFeatureTests {

    @Autowired MemberService memberService;
    @Autowired MemberRepository memberRepository;
    @Autowired PostService postService;
    @Autowired CommentService commentService;
    @Autowired CommentRepository commentRepository;
    @Autowired AuthController authController;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired jakarta.validation.Validator validator;

    private hello.board.member.dto.MemberResponse member(String email, String nickname) {
        return memberService.create(
                new MemberCreateRequest(email, "Password123", nickname)
        );
    }

    private Long memberId(String email, String nickname) {
        return member(email, nickname).memberId();
    }

    @Test
    @DisplayName("TC-008 存在しない投稿の取得確認")
    void tc008_missingPost() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> postService.findById(999999L)
        );

        assertEquals(ErrorCode.POST_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    @DisplayName("TC-009 正常な会員登録とパスワード非表示の確認")
    void tc009_memberCreate() {
        var result = member("tc009@example.com", "テスト太郎");

        assertNotNull(result.memberId());
        assertEquals("tc009@example.com", result.email());
        assertEquals("テスト太郎", result.nickname());
        assertFalse(result.toString().contains("Password123"));
    }

    @Test
    @DisplayName("TC-010～019 会員登    録時の入力値検証")
    void tc010to019_memberValidation() {
        assertTrue(validator.validate(
                new MemberCreateRequest("", "Password123", "test")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")));
    
        assertTrue(validator.validate(
                new MemberCreateRequest("test@", "Password123", "test")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")));

        assertTrue(validator.validate(
                new MemberCreateRequest("a@example.com", "", "test")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("password")));

        assertTrue(validator.validate(
                new MemberCreateRequest("a@example.com", "1234567", "test")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("password")));

        assertTrue(validator.validate(
                new MemberCreateRequest("a@example.com", "p".repeat(51), "test")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("password")));

        assertTrue(validator.validate(
                new MemberCreateRequest("a@example.com", "Password123", "")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("nickname")));

        assertTrue(validator.validate(
                new MemberCreateRequest("a@example.com", "Password123", "n".repeat(51))
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("nickname")));

        assertTrue(validator.validate(
                new MemberCreateRequest("a@example.com", "12345678", "n".repeat(50))
        ).isEmpty());
    }

    @Test
    @DisplayName("TC-020 メールアドレス重複登録の拒否確認")
    void tc020_duplicateEmailConstraint() {
        member("duplicate@example.com", "A");

        // 現在の実装では重複を事前確認せず、DBの一意制約によって拒否します。
        assertThrows(RuntimeException.class, () ->
                memberService.create(
                        new MemberCreateRequest(
                                "duplicate@example.com",
                                "Password123",
                                "B"
                        )
                )
        );
    }

    @Test
    @DisplayName("TC-021 日本語ニックネームの登録確認")
    void tc021_japaneseNickname() {
        assertEquals(
                "テスト花子",
                member("tc021@example.com", "テスト花子").nickname()
        );
    }

    @Test
    @DisplayName("TC-022 正常ログインとセッション保存の確認")
    void tc022_login() {
        var created = member("tc022@example.com", "LoginUser");
        MockHttpSession session = new MockHttpSession();

        var response = authController.login(
                new LoginRequest("tc022@example.com", "Password123"),
                session
        );

        assertEquals(
                created.memberId(),
                session.getAttribute(AuthController.LOGIN_MEMBER_ID)
        );
        assertEquals("tc022@example.com", response.email());
    }

    @Test
    @DisplayName("TC-026～027 存在しないメールアドレスと誤ったパスワードでのログイン拒否")
    void tc026to027_loginFailure() {
        assertThrows(IllegalArgumentException.class, () ->
                authController.login(
                        new LoginRequest("missing@example.com", "Password123"),
                        new MockHttpSession()
                )
        );

        member("tc027@example.com", "LoginUser");

        assertThrows(IllegalArgumentException.class, () ->
                authController.login(
                        new LoginRequest("tc027@example.com", "wrong-password"),
                        new MockHttpSession()
                )
        );
    }

    @Test
    @DisplayName("TC-028 ログアウト処理の確認")
    void tc028_logout() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthController.LOGIN_MEMBER_ID, 1L);

        authController.logout(session);

        assertTrue(session.isInvalid());
    }

    @Test
    @DisplayName("TC-029～030 ログイン状態の確認")
    void tc029to030_me() {
        var created = member("tc029@example.com", "MeUser");

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(
                AuthController.LOGIN_MEMBER_ID,
                created.memberId()
        );

        assertEquals(
                created.memberId(),
                authController.me(session).memberId()
        );

        assertThrows(
                IllegalStateException.class,
                () -> authController.me(new MockHttpSession())
        );
    }

    @Test
    @DisplayName("TC-031～032 会員情報の取得と存在しない会員の確認")
    void tc031to032_memberFind() {
        var created = member("tc031@example.com", "FindUser");

        assertEquals(
                created.memberId(),
                memberService.findById(created.memberId()).memberId()
        );

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> memberService.findById(999999L)
        );

        assertEquals(ErrorCode.MEMBER_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    @DisplayName("TC-033～034 ニックネームとパスワードの更新")
    void tc033to034_memberUpdate() {
        var created = member("tc033@example.com", "Before");

        memberService.update(
                created.memberId(),
                new MemberUpdateRequest(null, "After")
        );

        assertEquals(
                "After",
                memberService.findById(created.memberId()).nickname()
        );

        memberService.update(
                created.memberId(),
                new MemberUpdateRequest("NewPassword123", null)
        );

        assertTrue(passwordEncoder.matches(
                "NewPassword123",
                memberRepository.findById(created.memberId())
                        .orElseThrow()
                        .getPassword()
        ));
    }

    @Test
    @DisplayName("TC-035～037 会員情報更新時の入力値検証と空のPATCH")
    void tc035to037_memberUpdateValidation() {
        assertFalse(validator.validate(
                new MemberUpdateRequest("1234567", null)
        ).isEmpty());

        assertFalse(validator.validate(
                new MemberUpdateRequest(null, "n".repeat(51))
        ).isEmpty());

        assertTrue(validator.validate(
                new MemberUpdateRequest(null, null)
        ).isEmpty());
    }

    @Test
    @DisplayName("TC-038 会員削除の確認")
    void tc038_memberDelete() {
        var created = member("tc038@example.com", "DeleteMe");

        memberService.delete(created.memberId());

        assertFalse(memberRepository.existsById(created.memberId()));
    }

    @Test
    @DisplayName("TC-039 未ログイン状態での投稿作成拒否")
    void tc039_postWithoutLogin() {
        assertThrows(IllegalStateException.class, () ->
                postService.create(
                        new PostCreateRequest("title", "content"),
                        null
                )
        );
    }

    @Test
    @DisplayName("TC-040～045 投稿作成とタイトル文字数の境界値検証")
    void tc040to045_postCreateValidation() {
        Long id = memberId("tc040@example.com", "PostUser");

        var created = postService.create(
                new PostCreateRequest("正常タイトル", "本文"),
                id
        );

        assertNotNull(created.postId());

        assertTrue(validator.validate(
                new PostCreateRequest("", "本文")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("title")));

        assertTrue(validator.validate(
                new PostCreateRequest("タイトル", "")
        ).stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("content")));

        assertTrue(validator.validate(
                new PostCreateRequest("t".repeat(200), "本文")
        ).isEmpty());

        assertFalse(validator.validate(
                new PostCreateRequest("t".repeat(201), "本文")
        ).isEmpty());

        assertTrue(validator.validate(
                new PostCreateRequest("長文", "本文".repeat(10000))
        ).isEmpty());
    }

    @Test
    @DisplayName("TC-046～047 投稿詳細と投稿一覧の取得")
    void tc046to047_postRead() {
        Long id = memberId("tc046@example.com", "ReadUser");

        var created = postService.create(
                new PostCreateRequest("Read title", "Read content"),
                id
        );

        assertEquals(
                "Read content",
                postService.findById(created.postId()).content()
        );

        assertTrue(postService.findAll().stream()
                .anyMatch(p -> p.postId().equals(created.postId())));
    }

    @Test
    @DisplayName("TC-048～051 投稿更新・部分更新・境界値検証")
    void tc048to051_postUpdate() {
        Long id = memberId("tc048@example.com", "Owner");

        var post = postService.create(
                new PostCreateRequest("Old title", "Old content"),
                id
        );

        assertEquals(
                "New title",
                postService.update(
                        post.postId(),
                        new PostUpdateRequest("New title", null),
                        id
                ).title()
        );

        assertEquals(
                "New content",
                postService.update(
                        post.postId(),
                        new PostUpdateRequest(null, "New content"),
                        id
                ).content()
        );

        assertFalse(validator.validate(
                new PostUpdateRequest("t".repeat(201), null)
        ).isEmpty());
    }

    @Test
    @DisplayName("TC-052～053 未ログイン状態および他人の投稿の更新拒否")
    void tc052to053_postUpdateForbidden() {
        Long a = memberId("tc052a@example.com", "OwnerA");
        Long b = memberId("tc052b@example.com", "OwnerB");

        var post = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        assertThrows(IllegalStateException.class, () ->
                postService.update(
                        post.postId(),
                        new PostUpdateRequest("hack", null),
                        null
                )
        );

        assertThrows(IllegalStateException.class, () ->
                postService.update(
                        post.postId(),
                        new PostUpdateRequest("hack", null),
                        b
                )
        );
    }

    @Test
    @DisplayName("TC-054～057 投稿削除・所有者確認・コメント連携")
    void tc054to057_postDelete() {
        Long a = memberId("tc054a@example.com", "OwnerA");
        Long b = memberId("tc054b@example.com", "OwnerB");

        var post = postService.create(
                new PostCreateRequest("Delete title", "Body"),
                a
        );

        var comment = commentService.create(
                new CommentCreateRequest(post.postId(), "comment"),
                a
        );

        assertThrows(IllegalStateException.class, () ->
                postService.delete(post.postId(), b)
        );

        postService.delete(post.postId(), a);

        assertThrows(
                BusinessException.class,
                () -> postService.findById(post.postId())
        );

        assertFalse(commentRepository.existsById(comment.commentId()));
    }

    @Test
    @DisplayName("TC-058 未ログイン状態でのコメント作成拒否")
    void tc058_commentWithoutLogin() {
        Long a = memberId("tc058@example.com", "CommentUser");

        var post = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        assertThrows(IllegalStateException.class, () ->
                commentService.create(
                        new CommentCreateRequest(post.postId(), "comment"),
                        null
                )
        );
    }

    @Test
    @DisplayName("TC-059～063 コメント作成・入力値検証・存在しない投稿の確認")
    void tc059to063_commentCreate() {
        Long a = memberId("tc059@example.com", "CommentUser");

        var post = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        assertNotNull(commentService.create(
                new CommentCreateRequest(post.postId(), "正常コメント"),
                a
        ).commentId());

        assertFalse(validator.validate(
                new CommentCreateRequest(post.postId(), "")
        ).isEmpty());

        assertTrue(validator.validate(
                new CommentCreateRequest(post.postId(), "c".repeat(1000))
        ).isEmpty());

        assertFalse(validator.validate(
                new CommentCreateRequest(post.postId(), "c".repeat(1001))
        ).isEmpty());

        assertThrows(BusinessException.class, () ->
                commentService.create(
                        new CommentCreateRequest(999999L, "comment"),
                        a
                )
        );
    }

    @Test
    @DisplayName("TC-064～065 コメント一覧と詳細の取得")
    void tc064to065_commentRead() {
        Long a = memberId("tc064@example.com", "CommentUser");

        var post = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        var c = commentService.create(
                new CommentCreateRequest(post.postId(), "First comment"),
                a
        );

        assertEquals(
                1,
                commentService.findByPostId(post.postId()).size()
        );

        assertEquals(
                c.commentId(),
                commentService.findById(c.commentId()).commentId()
        );

        assertThrows(
                BusinessException.class,
                () -> commentService.findByPostId(999999L)
        );
    }

    @Test
    @DisplayName("TC-066～068 コメント更新と他人・未ログイン状態での更新拒否")
    void tc066to068_commentUpdate() {
        Long a = memberId("tc066a@example.com", "CommentA");
        Long b = memberId("tc066b@example.com", "CommentB");

        var post = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        var c = commentService.create(
                new CommentCreateRequest(post.postId(), "Before"),
                a
        );

        assertEquals(
                "After",
                commentService.update(
                        c.commentId(),
                        new CommentUpdateRequest("After"),
                        a
                ).content()
        );

        assertThrows(IllegalStateException.class, () ->
                commentService.update(
                        c.commentId(),
                        new CommentUpdateRequest("Hack"),
                        b
                )
        );

        assertThrows(IllegalStateException.class, () ->
                commentService.update(
                        c.commentId(),
                        new CommentUpdateRequest("Hack"),
                        null
                )
        );
    }

    @Test
    @DisplayName("TC-069～072 コメント削除・権限確認・存在しないIDの確認")
    void tc069to072_commentDelete() {
        Long a = memberId("tc069a@example.com", "CommentA");
        Long b = memberId("tc069b@example.com", "CommentB");

        var post = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        var c = commentService.create(
                new CommentCreateRequest(post.postId(), "Comment"),
                a
        );

        assertThrows(IllegalStateException.class, () ->
                commentService.delete(c.commentId(), b)
        );

        commentService.delete(c.commentId(), a);

        assertThrows(
                BusinessException.class,
                () -> commentService.findById(c.commentId())
        );

        assertThrows(BusinessException.class, () ->
                commentService.delete(999999L, a)
        );
    }

    @Test
    @DisplayName("TC-073～075 ログアウト・セッション分離・未認証リクエストの確認")
    void tc073to075_sessionSeparation() {
        Long a = memberId("tc073@example.com", "SessionUser");

        MockHttpSession sessionA = new MockHttpSession();
        MockHttpSession sessionB = new MockHttpSession();

        sessionA.setAttribute(AuthController.LOGIN_MEMBER_ID, a);

        assertEquals(a, authController.me(sessionA).memberId());
        assertThrows(
                IllegalStateException.class,
                () -> authController.me(sessionB)
        );

        authController.logout(sessionA);

        assertTrue(sessionA.isInvalid());
    }

    @Test
    @DisplayName("TC-078～080 存在しない会員・投稿・コメントの確認")
    void tc078to080_missingResources() {
        assertThrows(BusinessException.class, () ->
                memberService.update(
                        999999L,
                        new MemberUpdateRequest(null, "x")
                )
        );

        assertThrows(BusinessException.class, () ->
                postService.findById(999999L)
        );

        assertThrows(BusinessException.class, () ->
                commentService.findByPostId(999999L)
        );
    }

    @Test
    @DisplayName("TC-084～085 パスワード非表示と日時設定の確認")
    void tc084to085_passwordAndTimestamps() {
        var m = member("tc084@example.com", "TimeUser");

        assertFalse(m.toString().contains("Password123"));

        Long id = m.memberId();

        var p = postService.create(
                new PostCreateRequest("Title", "Body"),
                id
        );

        assertNotNull(p.createdAt());
        assertNotNull(p.updatedAt());
        assertNotNull(m.createdAt());
        assertNotNull(m.updatedAt());
    }

    @Test
    @DisplayName("TC-094～097 作成者情報と削除後のデータ整合性の確認")
    void tc094to097_dataIntegrity() {
        Long a = memberId("tc094@example.com", "Author");

        var p = postService.create(
                new PostCreateRequest("Title", "Body"),
                a
        );

        var c1 = commentService.create(
                new CommentCreateRequest(p.postId(), "C1"),
                a
        );

        commentService.create(
                new CommentCreateRequest(p.postId(), "C2"),
                a
        );

        assertEquals(a, p.memberId());
        assertEquals(a, c1.memberId());

        commentService.delete(c1.commentId(), a);

        assertEquals(
                1,
                commentService.findByPostId(p.postId()).size()
        );

        postService.delete(p.postId(), a);

        assertTrue(postService.findAll().stream()
                .noneMatch(x -> x.postId().equals(p.postId())));
    }
}