#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# FCM 로그 모니터링 스크립트
# =============================================================================
# Backend 컨테이너의 FCM 관련 로그를 실시간으로 모니터링합니다.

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
echo -e "${BLUE}║      📊 FCM 로그 모니터링                               ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════════════════════════╝${NC}"
echo ""

# 컨테이너 확인
if ! docker ps | grep -q "torocus-backend-app"; then
    echo -e "${RED}✗ Backend 앱 컨테이너가 실행 중이지 않습니다!${NC}"
    echo -e "${YELLOW}  컨테이너를 시작하세요: docker compose up -d backend-app${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Backend 앱 컨테이너 확인됨${NC}"
echo ""
echo -e "${CYAN}FCM 관련 로그를 실시간으로 모니터링합니다...${NC}"
echo -e "${YELLOW}종료하려면 Ctrl+C를 누르세요${NC}"
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# FCM 관련 로그 필터링
docker compose logs -f backend-app 2>&1 | grep --line-buffered -i -E "FCM|fcm|push|Push|notification|Notification" || true

