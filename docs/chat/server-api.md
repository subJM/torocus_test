# Chat Service API (Phase 4 Draft)

> 모든 REST 호출과 WebSocket 핸드셰이크는 `sessionId` 헤더(또는 쿼리스트링)에 TOROCUS 세션 값을 전달해야 합니다. 세션이 없거나 만료된 경우 `401 UNAUTHORIZED` 응답을 반환합니다.

## Conversation

### `GET /chat/conversations`  *(sessionId 헤더 필요)*
- Returns the list of conversations the authenticated user participates in.

### `POST /chat/conversations`
- Creates a new conversation (group or direct) on behalf of the authenticated user.
- Body:
  ```json
  {
    "type": "GROUP",
    "title": "팀 채팅방",
    "avatarUrl": "https://...",
    "memberIds": [10002, 10003]
  }
  ```
- Response: conversation id (number)

### `POST /chat/conversations/{conversationId}/members`
- Adds members to an existing group conversation (creator/admin only).
- Body: `{ "memberIds": [10003, 10004] }`

### `DELETE /chat/conversations/{conversationId}/members/{userId}`
- Removes a member from the conversation (self or admin initiated).

### `GET /chat/conversations/summary`
- 대화별 최신 메시지·읽지 않은 개수를 포함한 요약 리스트 반환

## Messages

### `POST /chat/conversations/{conversationId}/messages`
- Publishes a new chat message into Kafka for fan-out + persistence. Sender inferred from session.
- Body:
  ```json
  {
    "messageType": "TEXT",
    "payload": {
      "text": "안녕하세요"
    }
  }
  ```

### `GET /chat/conversations/{conversationId}/messages?cursor={id}&limit={n}`
- Returns historical messages for the authenticated participant. Paginates backward with `cursor`.

### `GET /chat/conversations/{conversationId}/messages/since?after={id}&limit={n}`
- after ID 이후 새 메시지를 정방향(오름차순)으로 스트리밍하여 멀티 디바이스 동기화 지원

### `POST /chat/conversations/{conversationId}/messages/{messageId}/read`
- Marks the given message as read for the authenticated user.

## Moderation

### `POST /chat/moderation/report`
- 신고 등록. Body 예시는 다음과 같습니다.
  ```json
  {
    "conversationId": 2001,
    "messageId": 9045,
    "reason": "욕설",
    "evidence": "캡처 URL"
  }
  ```
- 응답: 생성된 신고 ID (number)

### `POST /chat/moderation/block`
- 특정 사용자를 차단 (양방향 차단 아님). Body: `{ "blockedUserId": 10003 }`

### `DELETE /chat/moderation/block/{blockedUserId}`
- 위 차단을 해제.

### `POST /chat/moderation/conversations/{conversationId}/kick`
- 그룹 대화에서 구성원을 추방. Body: `{ "targetUserId": 10005 }`
- 요청자는 해당 대화의 `ADMIN` 이어야 함.

## Media

### `POST /chat/media/conversations/{conversationId}/presign`
- 미디어 업로드를 위한 Pre-signed URL 발급
- Body:
  ```json
  {
    "mediaType": "IMAGE",
    "fileName": "photo.png",
    "contentType": "image/png",
    "sizeBytes": 204800,
    "expireSeconds": 600
  }
  ```
- 응답: `{ "assetId": 3001, "uploadUrl": "https://s3..." }`

### `POST /chat/media/{assetId}/complete`
- 업로드 완료 보고 및 메시지 ID 연결. Body: `{ "messageId": 9045, "checksumSha256": "..." }`

### `GET /chat/media/{assetId}/download`
- 다운로드용 Pre-signed URL 반환 (대화 참여자만 접근 가능)

## Admin Moderation API (via `backend-admin`)

### `GET /admin/admin/chat/conversations`
- 대화방 목록 + 미읽음/참여자/마지막 메시지 요약, Query: `keyword`, `type`, `startDate`, `endDate`

### `GET /admin/admin/chat/conversations/{conversationId}/overview`
- 단일 방 요약 조회

### `GET /admin/admin/chat/conversations/{conversationId}/members`
- 참여 멤버 리스트 (뮤트 여부 포함)
- Query 파라미터: `userId` (사용자 ID 필터), `role` (OWNER/MEMBER), `muteStatus` (MUTED/NOT_MUTED)

### `GET /admin/admin/chat/conversations/{conversationId}/messages`
- 메시지 로그 + 전달/읽음 카운트, 필터: `senderId`, `messageType`, `search`, `startTime`, `endTime`

### `POST /admin/admin/chat/conversations/{conversationId}/members/{userId}/kick`
- 선택 멤버 추방

### `POST /admin/admin/chat/conversations/{conversationId}/members/{userId}/mute`
- Body: `{ "mutedUntil": 1735689600000 }` (millis), 해당 시각까지 뮤트

### `DELETE /admin/admin/chat/conversations/{conversationId}/members/{userId}/mute`
- 멤버 뮤트 해제

### `POST /admin/admin/chat/block`
- Body: `{ "blockerId": 1001, "blockedId": 2002 }` 사용자 차단(상호 통신 불가)

### `DELETE /admin/admin/chat/block?blockerId=1001&blockedId=2002`
- 차단 해제

### `GET /admin/admin/chat/reports`
- 신고 목록 + 필터 (`status`, `reporterId`, `accusedUserId`, `conversationId`, `messageId`, `search`)

### `POST /admin/admin/chat/reports/{reportId}/resolve`
- Body: 
  ```json
  {
    "status": "RESOLVED",
    "resolution": "욕설로 경고",
    "notifyReporter": true,
    "notificationChannel": "ADMIN_MANUAL",
    "notificationMessage": "신고하신 내용을 검토하여 조치했습니다."
  }
  ```
- 신고 처리/반려 시 신고자에게 알림 발송 옵션 제공
- `notifyReporter`가 true일 경우 `notificationMessage` 필수
- `notificationChannel`: ADMIN_MANUAL, SYSTEM_MESSAGE, EMAIL

## WebSocket

- URI: `ws://{host}/chat/ws`
- Authentication: same token strategy as existing session handshake (TBD)
- Broadcast: server pushes envelopes to every member currently connected.

## TODO (Phase 4 continuation)
- 멀티 디바이스 푸시/알림 연동 및 배달 상태 모니터링 대시보드
- 바이러스 스캔·콘텐츠 필터 등 업로드 검증 파이프라인 연계
- Spam / abuse detection hooks
- Bulk 읽음 동기화 API (관리자용 포함)
