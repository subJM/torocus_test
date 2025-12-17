# KakaoTalk-Style Chat Requirements & Roadmap

## 1. Product Vision
- **목표**: TOROCUS 플랫폼 이용자가 KakaoTalk 수준의 실시간 커뮤니케이션을 사용할 수 있도록 한다.
- **핵심 가치**: 즉각적인 대화, 안정적인 그룹 운영, 안전한 커뮤니티, 관리자 중심의 통제력.

## 2. 사용자 페르소나 & 시나리오
| 페르소나 | 니즈 | 대표 시나리오 |
| --- | --- | --- |
| 일반 사용자 (Trader) | 빠른 정보 공유, 멀티 디바이스 연동 | 모바일에서 그룹 대화 참여 → 데스크톱에서 이어보기 → 중요한 메시지 핀 고정 |
| 파워 유저 (Influencer) | 대규모 그룹 관리, 공지 방송 | 500명 그룹 운영 → 공지 브로드캐스트 → 참여자 뮤트/추방 |
| 관리자 (CS/운영) | 욕설/사기 탐지, 신고 처리 | 어드민 콘솔에서 실시간 모니터링 → 신고 메시지 확인 → 사용자 제재 |
| 보안팀 | 로그 감사, 포렌식 | 특정 기간 대화 검색 → 메시지 이력 Export |

## 3. 기능 요구사항
### 3.1 대화 유형
- **1:1 대화**: 두 사용자의 Direct Conversation
- **그룹 대화**: 최대 500명 (향후 1,000명 확장 고려)
- **공지 대화**: 운영팀이 전체 사용자에게 공지 (추후)

### 3.2 메시지 타입
- TEXT, IMAGE, FILE, STICKER, SYSTEM
- 향후 음성/동영상은 미디어 파이프라인 확정 후 추가

### 3.3 필수 기능
1. 실시간 메시지 전송/수신 (WebSocket)
2. 멀티 디바이스 동기화 (모바일/웹/어드민) **→ 새 메시지 since API 및 읽음/전달 상태 동기화 반영**
3. 읽음/배달 상태 (읽음 수 표시)
4. 메시지 검색 (클라이언트 로컬 + 서버 API)
5. 핀 고정, 메시지 북마크, 채팅 고정 **(요약 API를 통해 마지막 메시지/미읽음 수 노출)**
6. 멀티미디어 업로드 (S3 compatible storage)
7. 신고/차단, 욕설 필터 (욕설 사전 + ML API 연동 계획)
8. 관리자 강퇴, 일시 정지, 전체 공지
9. 대화 백업/복원 계획 (Kafka offset 기반)
10. GDPR 유사 삭제 요청 처리 (Soft Delete + Retention 정책)

## 4. 정책 & 제약
- **메시지 보존 기간**: 기본 180일, 운영자 설정 가능
- **파일 업로드 제한**: 20MB/파일, 허용 확장자 이미지·문서
- **욕설 정책**: 1회 경고 → 3회 자동 추방, 어드민 Review 큐 제공
- **신고**: 사용자 → 어드민 콘솔 → 처리(블록/경고/무시)
- **차단**: 양방향 블록, Direct Conversation 접근 금지
- **추방**: 그룹에서만 적용, 재가입은 그룹 관리자 승인 필요

## 5. 시스템 요구사항
- **Availability**: 99.5% 이상 (단일 리전)
- **Latency**: 메시지 왕복 지연 150ms 이하 (동일 리전)
- **Scalability**: Kafka 파티션 최소 6개, 수평 확장 가능한 WebSocket 노드
- **Security**: JWT 인증 연동, TLS, 메시지 저장 시 AES-256 at-rest
- **Observability**: Prometheus / Grafana 대시보드, ELK 로그 파이프라인

## 6. 아키텍처 로드맵
### Milestone M1 – Foundation *(완료)*
- WebFlux WebSocket 게이트웨이, Kafka 스토리지 구성
- 신규 채팅 테이블 생성, 인프라 도커라이즈

### Milestone M2 – Client & API *(진행 중)*
- 모바일 UI 확장 (카카오 스타일)
- 서버 채팅 API (Conversation/Message/Status) **베타 릴리스 완료**
- Kafka → DB 영속화 파이프라인 **Listener 연동 완료**
- 미디어 업로드 사전 준비 (Pre-signed URL) **S3 Presign API & 매핑 구현**
- **세션 기반 인증 가드레일 적용 (REST/WebSocket)**
- **신고/차단/추방 Moderation API 베타 구현**

### Milestone M3 – Admin Suite
- 실시간 모니터링 콘솔, 욕설 알람, 신고 워크플로우 **→ REST API/차단·뮤트/신고 처리 엔드포인트 구현 완료, UI 연동 대기**
- 그룹 관리 (초대, 추방, 권한 동기화) **→ 어드민용 강퇴/뮤트/차단 API 제공**
- 대화/사용자 감사 로그 및 통계

### Milestone M4 – Ops & Compliance
- End-to-end 테스트, 부하 테스트
- 배포 파이프라인 (GitHub Actions → Docker Registry)
- 보안 감사, 데이터 보존 정책 설정 문서화

## 7. API 아웃라인
### 7.1 Conversation
- `POST /chat/conversations` : Direct/Group 생성
- `GET /chat/conversations` : 내 대화 목록, 정렬/필터
- `POST /chat/conversations/{id}/members` : 멤버 초대, 역할 부여
- `DELETE /chat/conversations/{id}/members/{userId}` : 강퇴/탈퇴

### 7.2 Messages
- `POST /chat/conversations/{id}/messages` : 메시지 전송 (Kafka enqueue)
- `GET /chat/conversations/{id}/messages` : 히스토리 페이지네이션
- `POST /chat/conversations/{cid}/messages/{id}/read` : 읽음 처리 (단건/향후 bulk)
- `POST /chat/messages/report` : 신고 등록 *(차후)*

### 7.3 Media
- `POST /chat/media/presign` : 업로드용 서명 URL 발급
- `GET /chat/media/{id}` : 접근 제어 후 파일 제공

### 7.4 Admin 전용
- `GET /admin/chat/monitor/stream` : SSE 기반 실시간 모니터링
- `POST /admin/chat/conversations/{id}/mute` : 전체 뮤트/해제
- `POST /admin/chat/users/{id}/ban` : 플랫폼 수준 차단

## 8. UX 와이어프레임 초안 (요약)
- **채팅 리스트**: 상단 검색/공지 영역, 고정 대화, 최근 메시지/읽음 표시
- **대화 화면**: 버블형 메시지, 날짜 구분선, 빠른 이모티콘 트레이, 공지/핀 영역
- **멀티미디어 바텀シート**: 갤러리, 카메라, 파일, 명함 공유
- **관리자 콘솔**: 실시간 메시지 그리드, 신고 큐, 사용자 상세 패널

## 9. 위험요소 & 대응
| 위험 | 영향 | 대응 |
| --- | --- | --- |
| Kafka 장애 | 메시지 손실 | Multi-node 구성, ISR 모니터링 |
| 욕설 탐지 오탐 | 사용자 불만 | 화이트리스트, 수동 Review 모드 |
| 대규모 트래픽 | 지연 증가 | Auto-scaling 정책, Kafka 파티션 추가 |
| 미디어 저장 비용 | 운영비 상승 | 라이프사이클 정책, 압축, CDN 캐시 |
| 개인정보 보호 | 법적 이슈 | 암호화 저장, 접근 로그, 데이터 마스킹 |

## 10. 다음 단계 요약
1. 백엔드 채팅 기능 확장 (Milestone M2 상세 일정 수립)
2. 어드민 채팅 콘솔 UX 설계 및 PoC
3. 테스트/모니터링/배포 전략 수립 문서화
