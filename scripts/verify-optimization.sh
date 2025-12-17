#!/bin/bash
# 최적화 검증 스크립트
# 사용법: ./scripts/verify-optimization.sh

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}최적화 검증 스크립트${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# 데이터베이스 연결 정보 (환경 변수에서 가져오거나 기본값 사용)
DB_HOST="${DB_HOST:-mysql}"
DB_PORT="${DB_PORT:-3306}"
DB_NAME="${DB_NAME:-torocus}"
DB_USER="${DB_USER:-torocus_prod}"
DB_PASSWORD="${DB_PASSWORD:-Prod_Secure_Password_2024}"

# MySQL 클라이언트 확인
if ! command -v mysql &> /dev/null; then
    echo -e "${YELLOW}경고: mysql 클라이언트가 설치되어 있지 않습니다.${NC}"
    echo "일부 검증을 건너뜁니다."
    MYSQL_AVAILABLE=false
else
    MYSQL_AVAILABLE=true
fi

# =====================================================
# 1. 데이터베이스 연결 상태 확인
# =====================================================
echo -e "${BLUE}[1/4] 데이터베이스 연결 상태 확인${NC}"

if [ "$MYSQL_AVAILABLE" = true ]; then
    if mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASSWORD" -e "SELECT 1" "$DB_NAME" &> /dev/null; then
        echo -e "  ${GREEN}✓ 데이터베이스 연결 성공${NC}"
    else
        echo -e "  ${RED}✗ 데이터베이스 연결 실패${NC}"
        echo "  호스트: $DB_HOST:$DB_PORT"
        echo "  데이터베이스: $DB_NAME"
    fi
else
    echo -e "  ${YELLOW}⚠ MySQL 클라이언트 없음 - 건너뜀${NC}"
fi
echo ""

# =====================================================
# 2. 인덱스 확인
# =====================================================
echo -e "${BLUE}[2/4] 인덱스 확인${NC}"

if [ "$MYSQL_AVAILABLE" = true ]; then
    # 주요 인덱스 확인
    INDICES=(
        "sys_user_rebate_log:idx_rc_id_ydmstr"
        "user:idx_agency_delete_status"
        "user_game_log:idx_start_uid_status"
        "out_game_ogl_bill:idx_user_mstatus"
        "chat_message:idx_conversation_created"
        "chat_conversation_member:idx_user_conversation"
    )
    
    for index_info in "${INDICES[@]}"; do
        IFS=':' read -r table index_name <<< "$index_info"
        result=$(mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASSWORD" -N -e "SHOW INDEX FROM $table WHERE Key_name='$index_name'" "$DB_NAME" 2>/dev/null | wc -l)
        if [ "$result" -gt 0 ]; then
            echo -e "  ${GREEN}✓ $table.$index_name 존재${NC}"
        else
            echo -e "  ${RED}✗ $table.$index_name 없음${NC}"
        fi
    done
else
    echo -e "  ${YELLOW}⚠ MySQL 클라이언트 없음 - 건너뜀${NC}"
fi
echo ""

# =====================================================
# 3. 연결 풀 설정 확인 (설정 파일 검사)
# =====================================================
echo -e "${BLUE}[3/4] 연결 풀 설정 확인${NC}"

# DruidDataSource 설정 확인
APP_YML="torocus_backend/torocus-starter-app/src/main/resources/application-docker.yml"
if [ -f "$APP_YML" ]; then
    MAX_ACTIVE=$(grep -E "^  maxActive:" "$APP_YML" | awk '{print $2}')
    MIN_IDLE=$(grep -E "^  minIdle:" "$APP_YML" | awk '{print $2}')
    INITIAL_SIZE=$(grep -E "^  initialSize:" "$APP_YML" | awk '{print $2}')
    
    if [ "$MAX_ACTIVE" -ge 50 ] && [ "$MIN_IDLE" -ge 10 ] && [ "$INITIAL_SIZE" -ge 10 ]; then
        echo -e "  ${GREEN}✓ DruidDataSource 설정 최적화됨${NC}"
        echo "    maxActive: $MAX_ACTIVE, minIdle: $MIN_IDLE, initialSize: $INITIAL_SIZE"
    else
        echo -e "  ${YELLOW}⚠ DruidDataSource 설정 확인 필요${NC}"
        echo "    maxActive: $MAX_ACTIVE, minIdle: $MIN_IDLE, initialSize: $INITIAL_SIZE"
    fi
else
    echo -e "  ${RED}✗ $APP_YML 파일을 찾을 수 없음${NC}"
fi

# HikariCP 설정 확인
CHAT_CONFIG="torocus_backend/torocus-chat-service/src/main/java/com/brsx/torocus/chat/config/ChatDataSourceConfiguration.java"
if [ -f "$CHAT_CONFIG" ]; then
    if grep -q "setMaximumPoolSize(20)" "$CHAT_CONFIG" && grep -q "setMinimumIdle(5)" "$CHAT_CONFIG"; then
        echo -e "  ${GREEN}✓ HikariCP 설정 최적화됨${NC}"
    else
        echo -e "  ${YELLOW}⚠ HikariCP 설정 확인 필요${NC}"
    fi
else
    echo -e "  ${RED}✗ $CHAT_CONFIG 파일을 찾을 수 없음${NC}"
fi

# Redis 설정 확인
if [ -f "$APP_YML" ]; then
    REDIS_MAX_ACTIVE=$(grep -A 4 "lettuce:" "$APP_YML" | grep "max-active:" | awk '{print $2}')
    REDIS_MIN_IDLE=$(grep -A 4 "lettuce:" "$APP_YML" | grep "min-idle:" | awk '{print $2}')
    
    if [ "$REDIS_MAX_ACTIVE" -ge 30 ] && [ "$REDIS_MIN_IDLE" -ge 5 ]; then
        echo -e "  ${GREEN}✓ Redis 연결 풀 설정 최적화됨${NC}"
        echo "    max-active: $REDIS_MAX_ACTIVE, min-idle: $REDIS_MIN_IDLE"
    else
        echo -e "  ${YELLOW}⚠ Redis 연결 풀 설정 확인 필요${NC}"
        echo "    max-active: $REDIS_MAX_ACTIVE, min-idle: $REDIS_MIN_IDLE"
    fi
fi
echo ""

# =====================================================
# 4. 쿼리 실행 계획 확인 (예시)
# =====================================================
echo -e "${BLUE}[4/4] 쿼리 실행 계획 확인 (예시)${NC}"

if [ "$MYSQL_AVAILABLE" = true ]; then
    # 예시 쿼리 실행 계획 확인
    echo -e "  ${YELLOW}주요 쿼리 실행 계획:${NC}"
    
    # sys_user_rebate_log 조회 예시
    echo "  - sys_user_rebate_log 일별 조회:"
    mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASSWORD" -e "EXPLAIN SELECT SUM(rc_amount) FROM sys_user_rebate_log WHERE rc_id = 1 AND gmt_create_ydmstr = CURDATE()" "$DB_NAME" 2>/dev/null | tail -n +2 || echo "    쿼리 실행 실패"
    
    echo ""
    echo "  - user 대리인별 조회:"
    mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASSWORD" -e "EXPLAIN SELECT * FROM user WHERE agency_id = 1 AND is_delete = 0 AND status = 1 LIMIT 10" "$DB_NAME" 2>/dev/null | tail -n +2 || echo "    쿼리 실행 실패"
else
    echo -e "  ${YELLOW}⚠ MySQL 클라이언트 없음 - 건너뜀${NC}"
    echo "  수동으로 다음 명령어로 확인하세요:"
    echo "    EXPLAIN SELECT ... FROM ... WHERE ..."
fi
echo ""

# =====================================================
# 완료 메시지
# =====================================================
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}검증 완료!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo "추가 확인 사항:"
echo "  1. 애플리케이션 로그에서 연결 풀 통계 확인"
echo "  2. Spring Boot Actuator 엔드포인트 확인:"
echo "     - /actuator/metrics/jdbc.connections.active"
echo "     - /actuator/metrics/hikaricp.connections.active"
echo "  3. 느린 쿼리 로그 확인 (MySQL slow query log)"
echo "  4. 데이터베이스 모니터링 도구 사용 (예: MySQL Workbench, phpMyAdmin)"

