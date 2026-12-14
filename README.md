# Board Project

Spring Boot 기반 게시판 프로젝트입니다.

## 사용 기술

- Java 17
- Spring Boot 4.1.1
- Gradle
- Spring Data JPA
- Spring Security
- Bean Validation
- H2 Database
- HTML / CSS / JavaScript

## 주요 구성

- `member`: 회원 및 인증 관련 기능
- `post`: 게시글 관련 기능
- `comment`: 댓글 관련 기능
- `global`: 공통 설정, 예외 처리 및 응답 구조
- `src/main/resources/static`: 정적 웹 페이지
- `src/test`: 테스트 코드

## 실행 환경

- JDK 17 이상
- 인터넷 연결 (Gradle 의존성 다운로드용)

## 실행 방법

Windows:

```bat
gradlew.bat bootRun
```

macOS / Linux:

```bash
./gradlew bootRun
```

테스트 실행:

Windows:
```bat
gradlew.bat test
```

macOS / Linux:
```bash
./gradlew test
```

## 데이터베이스

기본 설정은 로컬 H2 데이터베이스를 사용합니다. `src/main/resources/application.properties`에서 접속 설정을 확인할 수 있습니다.

## 참고

`.gradle`, `build`, `.idea` 등 로컬 캐시 및 IDE/빌드 산출물은 저장소에 포함하지 않습니다.
