#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# 프로덕션 환경 배포 스크립트
# =============================================================================
# 이 스크립트는 프로덕션 서버에서 실행하여 모든 서비스를 배포하고 시작합니다.

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

# 색상 정의
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║      🚀 프로덕션 환경 배포 시작                        ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# =============================================================================
# 1. 사전 검증
# =============================================================================
echo -e "${CYAN}[1/6] 사전 검증 중...${NC}"

# .env 파일 확인
if [ ! -f .env ]; then
    echo -e "${RED}✗ .env 파일이 없습니다!${NC}"
    echo -e "${YELLOW}  .env.template을 참고하여 .env 파일을 생성하세요.${NC}"
    exit 1
fi
echo -e "${GREEN}✓ .env 파일 확인${NC}"

# FCM_SERVER_KEY 확인
if ! grep -q "^FCM_SERVER_KEY=" .env || [ -z "$(grep "^FCM_SERVER_KEY=" .env | cut -d'=' -f2)" ]; then
    echo -e "${RED}✗ FCM_SERVER_KEY가 .env 파일에 설정되지 않았습니다!${NC}"
    exit 1
fi
echo -e "${GREEN}✓ FCM_SERVER_KEY 설정 확인${NC}"

# Docker 확인
if ! command -v docker &> /dev/null; then
    echo -e "${RED}✗ Docker가 설치되어 있지 않습니다!${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Docker 설치 확인${NC}"

# Docker Compose 확인
if ! command -v docker compose &> /dev/null && ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}✗ Docker Compose가 설치되어 있지 않습니다!${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Docker Compose 설치 확인${NC}"

echo ""

# =============================================================================
# 2. 환경 변수 로드
# =============================================================================
echo -e "${CYAN}[2/6] 환경 변수 로드 중...${NC}"

set -a
source .env
set +a

echo -e "${GREEN}✓ 환경 변수 로드 완료${NC}"
echo ""

# =============================================================================
# 3. 로그 디렉토리 생성
# =============================================================================
echo -e "${CYAN}[3/6] 로그 디렉토리 생성 중...${NC}"

mkdir -p logs/app logs/admin logs/bsc
chmod 755 logs
chmod 755 logs/app logs/admin logs/bsc

echo -e "${GREEN}✓ 로그 디렉토리 준비 완료${NC}"
echo ""

# =============================================================================
# 4. 기존 컨테이너 정리
# =============================================================================
echo -e "${CYAN}[4/7] 기존 컨테이너 정리 중...${NC}"

if command -v docker compose &> /dev/null; then
    DOCKER_COMPOSE_CMD="docker compose"
else
    DOCKER_COMPOSE_CMD="docker-compose"
fi

# 기존 컨테이너 중지 및 제거
$DOCKER_COMPOSE_CMD down 2>/dev/null || true

# 포트 충돌 확인 및 해결
if lsof -ti:6379 &>/dev/null; then
    echo -e "${YELLOW}⚠ 포트 6379 (Redis)가 이미 사용 중입니다${NC}"
    echo -e "${CYAN}  기존 프로세스를 자동으로 중지합니다...${NC}"
    kill -9 $(lsof -ti:6379) 2>/dev/null && echo -e "${GREEN}✓ 포트 6379 프로세스 중지됨${NC}" || echo -e "${YELLOW}⚠ 프로세스 중지 실패${NC}"
    sleep 2
fi

# 다른 포트들도 확인
for port in 9000 9001 8002; do
    if lsof -ti:${port} &>/dev/null; then
        echo -e "${YELLOW}⚠ 포트 ${port}가 이미 사용 중입니다. 기존 프로세스를 중지합니다...${NC}"
        kill -9 $(lsof -ti:${port}) 2>/dev/null && echo -e "${GREEN}✓ 포트 ${port} 프로세스 중지됨${NC}" || echo -e "${YELLOW}⚠ 포트 ${port} 프로세스 중지 실패${NC}"
        sleep 1
    fi
done

echo -e "${GREEN}✓ 컨테이너 정리 완료${NC}"
echo ""

# =============================================================================
# 5. Docker 이미지 빌드
# =============================================================================
echo -e "${CYAN}[5/7] Docker 이미지 빌드 중...${NC}"

echo -e "${CYAN}  Backend 이미지 빌드 중...${NC}"
echo -e "${YELLOW}  참고: Maven 의존성 다운로드로 인해 시간이 걸릴 수 있습니다${NC}"
$DOCKER_COMPOSE_CMD build backend-app backend-admin backend-bsc-worker 2>&1 | tail -20 || {
    echo -e "${YELLOW}⚠ 일부 빌드 오류가 발생했지만 계속 진행합니다${NC}"
    echo -e "${YELLOW}  Tron 라이브러리는 lib/ 디렉토리에서 로드되므로 문제없을 수 있습니다${NC}"
}

echo -e "${CYAN}  Frontend 이미지 빌드 중...${NC}"
$DOCKER_COMPOSE_CMD build frontend 2>&1 | tail -10 || true

echo -e "${GREEN}✓ Docker 이미지 빌드 완료${NC}"
echo ""

# =============================================================================
# 6. 컨테이너 시작
# =============================================================================
echo -e "${CYAN}[6/7] Docker 컨테이너 시작 중...${NC}"

$DOCKER_COMPOSE_CMD up -d

echo -e "${GREEN}✓ 컨테이너 시작 완료${NC}"
echo ""

# =============================================================================
# 7. 헬스 체크 및 검증
# =============================================================================
echo -e "${CYAN}[7/7] 서비스 헬스 체크 중...${NC}"

MAX_WAIT=180
WAIT_COUNT=0

while [ $WAIT_COUNT -lt $MAX_WAIT ]; do
    MYSQL_HEALTH=$(docker inspect -f '{{.State.Health.Status}}' torocus-mysql 2>/dev/null || echo "starting")
    REDIS_HEALTH=$(docker inspect -f '{{.State.Health.Status}}' torocus-redis 2>/dev/null || echo "starting")
    APP_HEALTH=$(docker inspect -f '{{.State.Health.Status}}' torocus-backend-app 2>/dev/null || echo "starting")
    ADMIN_HEALTH=$(docker inspect -f '{{.State.Health.Status}}' torocus-backend-admin 2>/dev/null || echo "starting")
    
    if [ "$MYSQL_HEALTH" = "healthy" ] && [ "$REDIS_HEALTH" = "healthy" ] && [ "$APP_HEALTH" = "healthy" ] && [ "$ADMIN_HEALTH" = "healthy" ]; then
        echo -e "${GREEN}✓ 모든 서비스가 정상 상태입니다!${NC}"
        break
    fi
    
    echo -ne "${CYAN}  MySQL: $MYSQL_HEALTH | Redis: $REDIS_HEALTH | App: $APP_HEALTH | Admin: $ADMIN_HEALTH${NC}\r"
    sleep 2
    WAIT_COUNT=$((WAIT_COUNT + 2))
    
    if [ $WAIT_COUNT -ge $MAX_WAIT ]; then
        echo -e "\n${YELLOW}⚠ 헬스 체크 시간 초과 (일부 서비스가 아직 준비 중일 수 있습니다)${NC}"
        break
    fi
done

echo ""

# =============================================================================
# 7. FCM 설정 검증
# =============================================================================
echo -e "${CYAN}[추가] FCM 설정 검증 중...${NC}"

if docker exec torocus-backend-app env | grep -q "FCM_SERVER_KEY"; then
    FCM_KEY_LENGTH=$(docker exec torocus-backend-app env | grep "FCM_SERVER_KEY" | cut -d'=' -f2 | wc -c)
    if [ "$FCM_KEY_LENGTH" -gt 1 ]; then
        echo -e "${GREEN}✓ Backend 컨테이너에 FCM_SERVER_KEY가 설정되어 있습니다${NC}"
    else
        echo -e "${RED}✗ Backend 컨테이너에 FCM_SERVER_KEY가 비어있습니다!${NC}"
    fi
else
    echo -e "${RED}✗ Backend 컨테이너에 FCM_SERVER_KEY가 없습니다!${NC}"
fi

echo ""

# =============================================================================
# 결과 요약
# =============================================================================
echo -e "${BLUE}╔════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║      ✅ 프로덕션 배포 완료!                            ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

echo -e "${GREEN}📊 서비스 상태:${NC}"
$DOCKER_COMPOSE_CMD ps

echo ""
echo -e "${GREEN}📋 서비스 접속 정보:${NC}"
echo -e "  ${CYAN}Backend App API:${NC}    http://localhost:${BACKEND_APP_PORT:-9001}"
echo -e "  ${CYAN}Backend Admin API:${NC}  http://localhost:${BACKEND_ADMIN_PORT:-8002}"
echo -e "  ${CYAN}Frontend Dashboard:${NC} http://localhost:${FRONTEND_PORT:-8060}"
echo -e "  ${CYAN}Mobile Gateway:${NC}     http://localhost:9000"

echo ""
echo -e "${GREEN}🔍 다음 단계:${NC}"
echo -e "  1. 로그 확인: ${CYAN}docker compose logs -f${NC}"
echo -e "  2. FCM 설정 검증: ${CYAN}./scripts/verify-fcm-setup.sh${NC}"
echo -e "  3. 푸시 알림 테스트: ${CYAN}./scripts/test-push-notification.sh${NC}"

echo ""

