-- =====================================================
-- 데이터베이스 인덱스 최적화 스크립트
-- =====================================================
-- 이 스크립트는 주요 테이블에 성능 향상을 위한 인덱스를 추가합니다.
-- 실행 전에 백업을 권장합니다.
-- =====================================================

USE torocus;

-- =====================================================
-- 1. sys_user_rebate_log 테이블 인덱스 최적화
-- =====================================================
-- rc_id와 gmt_create_ydmstr 복합 인덱스 (일별 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_rc_id_ydmstr` ON `sys_user_rebate_log` (`rc_id`, `gmt_create_ydmstr`);

-- rc_id와 gmt_create_ydstr 복합 인덱스 (월별 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_rc_id_ydstr` ON `sys_user_rebate_log` (`rc_id`, `gmt_create_ydstr`);

-- rc_id와 status 복합 인덱스 (상태별 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_rc_id_status` ON `sys_user_rebate_log` (`rc_id`, `status`);

-- =====================================================
-- 2. user 테이블 인덱스 최적화
-- =====================================================
-- agency_id, is_delete, status 복합 인덱스 (대리인별 사용자 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_agency_delete_status` ON `user` (`agency_id`, `is_delete`, `status`);

-- invite_id 인덱스 (추천인 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_invite_id` ON `user` (`invite_id`);

-- phone 인덱스 (전화번호 조회 최적화, UNIQUE가 아닌 경우)
-- 이미 UNIQUE KEY가 있다면 인덱스는 자동 생성됨

-- =====================================================
-- 3. user_game_log 테이블 인덱스 최적화
-- =====================================================
-- start_uid 인덱스 (이미 존재할 수 있음, 확인 후 추가)
-- CREATE INDEX IF NOT EXISTS `idx_start_uid` ON `user_game_log` (`start_uid`);

-- rec_uid 인덱스 (이미 존재할 수 있음, 확인 후 추가)
-- CREATE INDEX IF NOT EXISTS `idx_rec_uid` ON `user_game_log` (`rec_uid`);

-- start_uid와 status 복합 인덱스
CREATE INDEX IF NOT EXISTS `idx_start_uid_status` ON `user_game_log` (`start_uid`, `status`);

-- rec_uid와 status 복합 인덱스
CREATE INDEX IF NOT EXISTS `idx_rec_uid_status` ON `user_game_log` (`rec_uid`, `status`);

-- created 인덱스 (시간순 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_created` ON `user_game_log` (`created`);

-- =====================================================
-- 4. out_game_ogl_bill 테이블 인덱스 최적화
-- =====================================================
-- user_id와 mstatus 복합 인덱스 (사용자별 상태 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_user_mstatus` ON `out_game_ogl_bill` (`user_id`, `mstatus`);

-- matchid 인덱스 (매치 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_matchid` ON `out_game_ogl_bill` (`matchid`);

-- gmt_create 인덱스 (시간순 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_gmt_create` ON `out_game_ogl_bill` (`gmt_create`);

-- =====================================================
-- 5. chat_message 테이블 인덱스 최적화
-- =====================================================
-- conversation_id와 created_at 복합 인덱스 (대화별 시간순 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_conversation_created` ON `chat_message` (`conversation_id`, `created_at`);

-- conversation_id와 id 복합 인덱스 (커서 기반 페이지네이션 최적화)
CREATE INDEX IF NOT EXISTS `idx_conversation_id` ON `chat_message` (`conversation_id`, `id`);

-- sender_id 인덱스 (발신자별 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_sender_id` ON `chat_message` (`sender_id`);

-- =====================================================
-- 6. chat_conversation_member 테이블 인덱스 최적화
-- =====================================================
-- user_id와 conversation_id 복합 인덱스 (사용자별 대화 조회 최적화)
-- PRIMARY KEY가 이미 (conversation_id, user_id)이므로 추가 인덱스는 필요 없을 수 있음
-- 하지만 user_id로만 조회하는 경우를 위해 역순 인덱스 추가
CREATE INDEX IF NOT EXISTS `idx_user_conversation` ON `chat_conversation_member` (`user_id`, `conversation_id`);

-- =====================================================
-- 7. user_wallet 테이블 인덱스 최적화
-- =====================================================
-- uid는 이미 UNIQUE KEY로 인덱스가 있음

-- =====================================================
-- 8. user_wallet_log 테이블 인덱스 최적화
-- =====================================================
-- uid와 type, created 복합 인덱스 (사용자별 타입별 시간순 조회)
CREATE INDEX IF NOT EXISTS `idx_uid_type_created` ON `user_wallet_log` (`uid`, `type`, `created`);

-- =====================================================
-- 9. user_apply_log 테이블 인덱스 최적화 (친구 요청 등)
-- =====================================================
-- fid와 status 복합 인덱스 (받은 요청 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_fid_status` ON `user_apply_log` (`fid`, `status`);

-- uid와 fid 복합 인덱스 (중복 확인 최적화)
CREATE INDEX IF NOT EXISTS `idx_uid_fid` ON `user_apply_log` (`uid`, `fid`);

-- =====================================================
-- 10. user_friend 테이블 인덱스 최적화
-- =====================================================
-- uid와 fid 복합 인덱스 (친구 관계 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_uid_fid` ON `user_friend` (`uid`, `fid`);

-- fid와 uid 복합 인덱스 (역방향 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_fid_uid` ON `user_friend` (`fid`, `uid`);

-- =====================================================
-- 11. sys_user 테이블 인덱스 최적화
-- =====================================================
-- agency_id 인덱스 (대리인별 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_agency_id` ON `sys_user` (`agency_id`);

-- invite_code 인덱스 (초대 코드 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_invite_code` ON `sys_user` (`invite_code`);

-- =====================================================
-- 12. user_login_log 테이블 인덱스 최적화
-- =====================================================
-- uid와 created 복합 인덱스 (사용자별 시간순 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_uid_created` ON `user_login_log` (`uid`, `created`);

-- =====================================================
-- 13. hot_wallet_deposit_log 테이블 인덱스 최적화
-- =====================================================
-- user_id와 status 복합 인덱스 (사용자별 상태 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_user_status` ON `hot_wallet_deposit_log` (`user_id`, `status`);

-- coin_type과 status 복합 인덱스 (코인별 상태 조회 최적화)
CREATE INDEX IF NOT EXISTS `idx_coin_status` ON `hot_wallet_deposit_log` (`coin_type`, `status`);

-- tx_hash 인덱스 (트랜잭션 해시 조회 최적화, UNIQUE 권장)
CREATE UNIQUE INDEX IF NOT EXISTS `uk_tx_hash` ON `hot_wallet_deposit_log` (`tx_hash`);

-- =====================================================
-- 완료 메시지
-- =====================================================
SELECT '인덱스 최적화 완료!' AS message;

