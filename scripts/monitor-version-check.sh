#!/bin/bash
# 버전 체크 로그 모니터링 스크립트

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║     버전 체크 로그 모니터링                                ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""
echo -e "${YELLOW}버전 관련 로그를 모니터링합니다...${NC}"
echo -e "${YELLOW}앱을 재시작하면 버전 체크 로그가 표시됩니다.${NC}"
echo -e "${YELLOW}종료하려면 Ctrl+C를 누르세요.${NC}"
echo ""

adb logcat -c  # 로그 클리어
adb logcat | grep --line-buffered -E "StartActivity|VersionUtils|UpdateAppManager|Version Check" | while read line; do
    if echo "$line" | grep -q "Version Check"; then
        echo -e "${GREEN}[버전 체크]${NC} $line"
    elif echo "$line" | grep -q "Update needed"; then
        echo -e "${YELLOW}[업데이트 필요]${NC} $line"
    elif echo "$line" | grep -q "VersionUtils"; then
        echo -e "${BLUE}[버전 비교]${NC} $line"
    else
        echo "$line"
    fi
done

