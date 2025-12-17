# Torocus Chat Infrastructure (Phase 1)

## Goals

- KakaoTalk 수준의 안정적인 실시간 메시징 파이프라인
- 모바일/웹/어드민 간 동일한 메시징 백플레인 공유
- 향후 알림, 검색, 분석 기능을 손쉽게 붙일 수 있는 확장성

## 컴포넌트

| 레이어 | 기술 | 역할 |
| --- | --- | --- |
| Gateway | Nginx (기존) | `/ws/chat` WebSocket 트래픽 프록시
| Realtime Service | `torocus-chat-service` (WebFlux + Spring Kafka) | 세션 관리, 메시지 Fan-out, Kafka 브릿지
| Message Queue | Apache Kafka | 내구성과 확장성을 위한 로그 저장/스트리밍
| Persistence | MySQL (신규 테이블) + Redis | 대화/메시지/멤버십 저장, 세션 상태 캐싱
| Storage | S3 호환 스토리지(차후) | 미디어 메시지 보관

## 데이터 플로우

1. 클라이언트가 `/ws/chat` WebSocket 에 연결하면서 `sessionId`(TOROCUS 세션) 를 헤더 또는 쿼리로 전달 → 세션 유효성 검증 실패 시 즉시 4401 코드로 종료
2. `ChatSessionRegistry` 가 세션을 등록하고 사용자 ↔ 세션 매핑 유지, heartbeat 기반 상태 체크
3. 클라이언트가 `ChatEnvelope` JSON 을 전송 → `ChatMessageDispatcher` 가 Kafka Topic (`torocus.chat.messages`) 으로 발행
4. `ChatMessageListener` 가 Topic 을 구독하여 참여자 세션으로 Fan-out
5. **동일 리스너가 `ChatMessageService.persistFromKafka` 를 호출해 MySQL `chat_message` + `chat_message_status` 에 즉시 영속화**
6. 어드민/모바일 REST API 가 `/chat/conversations/**` 엔드포인트를 통해 대화 목록, 메시지 히스토리, 읽음 처리 수행 (모든 REST 요청은 `sessionId` 헤더 인증 필수)
7. **신고/차단/추방 요청은 `ChatModerationService` 를 거쳐 DB(`chat_message_report`, `chat_user_block`) 와 대화 서비스에 반영되며, 향후 `torocus.chat.control` 토픽으로 실시간 제어 신호를 발행할 예정**
8. **멀티 디바이스 동기화: `/messages/since` API 로 신규 메시지를 정방향 스트리밍하고, `chat_message_status` 를 이용해 delivered/read 상태 및 unread count 를 갱신**
9. 어드민 서비스는 동일 Topic 을 구독하여 실시간 모니터링/감시 수행 예정

## 핵심 토픽
- `torocus.chat.messages` : 대화 메시지 실시간 스트림
- `torocus.chat.control` : 관리자 통제(추방, 공지 등) 메시지 (차후)

## DB 스키마 (요약)

```sql
chat_conversation
-----------------
- id (PK)
- type (DIRECT, GROUP)
- title
- created_by
- created_at

chat_conversation_member
------------------------
- conversation_id (FK)
- user_id (FK)
- role (MEMBER, ADMIN)
- joined_at
- muted_until

chat_message
------------
- id (PK)
- conversation_id
- sender_id
- message_type (TEXT, IMAGE, FILE, SYSTEM)
- content (JSON)
- created_at
- kafka_offset (for replay)

chat_message_status
-------------------
- message_id
- user_id
- read_at
- delivered_at
```

## 차후 작업
- 다중 파티션 전략 확정 및 Kafka ACL 구성
- 메시지 영속화 배치 또는 Kafka Streams 파이프라인 도입
- 욕설/스팸 탐지 ML 파이프라인 연결
- 어드민 대시보드와 지표 수집 (Prometheus + Grafana)
