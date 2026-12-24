# Relay

스페이스와 채널 단위로 대화하는 실시간 메신저입니다. 협업툴로 확장하는 중입니다.

- 서비스: https://relay.splleat.com
- API 문서: https://relay.splleat.com/swagger-ui/index.html

<img src="docs/img/dm.png" alt="DM" width="800">

## 주요 기능

- 회원가입, 로그인 (세션)
- 스페이스: 가입 시 개인 스페이스 생성, 공유 스페이스 생성과 이메일 초대
- 채널: 스페이스 채널, 1:1 DM
- 메시지: 실시간 수신, 이전 메시지 불러오기(커서 페이징)
- 파일: 프로필 이미지, 메시지 첨부파일

## 기술 스택

- Kotlin, Spring Boot 4, Spring Security, Spring Session, Spring Data JPA, Flyway, MySQL, Redis, WebSocket(STOMP), Cloudflare R2
- React, TypeScript
- Docker Compose, GitHub Actions, Google Cloud Platform, Nginx

## 구조

| 모듈 | 역할 |
|---|---|
| `relay-core` | 도메인, 유스케이스, 저장소, 스토리지 연동 |
| `relay-app` | REST API, WebSocket, 인증 설정 |
| `relay-web` | React 프론트엔드 |

<img src="docs/img/relay.jpg" alt="아키텍처" width="800">

프론트엔드와 API를 같은 도메인에서 제공합니다. 그래서 CORS 설정 없이 세션 쿠키와 CSRF 토큰을 그대로 사용합니다.

## 문제 해결 기록

- [모든 API 호출이 300ms나 걸린 이유](docs/01-slow-api-response.md)

## 로컬 실행

1. `.env.example`을 `.env`로 복사하고 값을 채웁니다. 파일 기능에 S3 호환 스토리지(R2 등)의 키가 필요합니다.
2. `docker compose -f compose.yaml -f compose.dev.yaml up -d` (MySQL, Redis)
3. `./gradlew :relay-app:bootRun`, `cd relay-web && npm install && npm run dev`
