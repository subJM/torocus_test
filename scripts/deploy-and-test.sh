#!/bin/bash
# 배포 및 테스트 통합 스크립트

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║     배포 및 테스트 시작                                    ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════╝${NC}"
echo ""

# 1. 버전 확인
echo -e "${YELLOW}[1/6] 버전 정보 확인${NC}"
cd android_app
VERSION=$(grep "^VERSION_NAME=" version.properties | cut -d'=' -f2)
VERSION_CODE=$(grep "^VERSION_CODE=" version.properties | cut -d'=' -f2)
cd ..
echo -e "${GREEN}✓ 현재 버전: ${VERSION} (versionCode: ${VERSION_CODE})${NC}"
echo ""

# 2. APK 확인
echo -e "${YELLOW}[2/6] APK 파일 확인${NC}"
RELEASE_APK="android_app/app/build/outputs/apk/release/chronomancer_v${VERSION}.apk"
if [ -f "$RELEASE_APK" ]; then
    APK_SIZE=$(ls -lh "$RELEASE_APK" | awk '{print $5}')
    echo -e "${GREEN}✓ Release APK 확인: ${APK_SIZE}${NC}"
else
    echo -e "${RED}✗ Release APK 없음. 먼저 빌드하세요.${NC}"
    exit 1
fi
echo ""

# 3. 서버 버전 업데이트 (Docker 환경 확인)
echo -e "${YELLOW}[3/6] 서버 버전 업데이트 준비${NC}"
if docker compose ps mysql 2>/dev/null | grep -q "Up"; then
    echo -e "${GREEN}✓ MySQL 컨테이너 실행 중${NC}"
    echo -e "${YELLOW}  서버 버전 업데이트 실행 중...${NC}"
    ./scripts/update-server-version.sh "$VERSION" 2>/dev/null || echo -e "${YELLOW}  ⚠ 로컬 환경에서는 서버 업데이트를 건너뜁니다.${NC}"
else
    echo -e "${YELLOW}⚠ MySQL 컨테이너가 실행 중이 아닙니다.${NC}"
    echo -e "${YELLOW}  서버 버전 업데이트는 건너뜁니다.${NC}"
fi
echo ""

# 4. Android 디바이스 확인
echo -e "${YELLOW}[4/6] Android 디바이스 확인${NC}"
DEVICE_COUNT=$(adb devices 2>/dev/null | grep -v "List" | grep "device" | wc -l | tr -d ' ')
if [ "$DEVICE_COUNT" -gt 0 ]; then
    echo -e "${GREEN}✓ 연결된 디바이스: ${DEVICE_COUNT}개${NC}"
    adb devices | grep "device" | grep -v "List"
else
    echo -e "${YELLOW}⚠ 연결된 Android 디바이스가 없습니다.${NC}"
    echo -e "${YELLOW}  AVD를 실행하거나 실제 디바이스를 연결하세요.${NC}"
fi
echo ""

# 5. APK 설치 (디바이스가 있는 경우)
if [ "$DEVICE_COUNT" -gt 0 ]; then
    echo -e "${YELLOW}[5/6] APK 설치${NC}"
    echo -e "${YELLOW}  기존 앱 제거 중...${NC}"
    adb uninstall com.torocus23 2>/dev/null || echo -e "${YELLOW}  기존 앱 없음 (정상)${NC}"
    
    echo -e "${YELLOW}  새 APK 설치 중...${NC}"
    if adb install -r "$RELEASE_APK" 2>/dev/null; then
        echo -e "${GREEN}✓ APK 설치 완료${NC}"
    else
        echo -e "${RED}✗ APK 설치 실패${NC}"
    fi
else
    echo -e "${YELLOW}[5/6] APK 설치 건너뜀 (디바이스 없음)${NC}"
fi
echo ""

# 6. 테스트 가이드
echo -e "${YELLOW}[6/6] 테스트 가이드${NC}"
echo -e "${BLUE}다음 단계를 수행하세요:${NC}"
echo ""
echo -e "${GREEN}1. 앱 실행 및 버전 확인${NC}"
echo "   adb shell am start -n com.torocus23/.activitys.StartActivity"
echo ""
echo -e "${GREEN}2. 로그 모니터링${NC}"
echo "   adb logcat | grep -E 'StartActivity|VersionUtils|UpdateAppManager'"
echo ""
echo -e "${GREEN}3. 버전 정보 확인${NC}"
echo "   adb shell dumpsys package com.torocus23 | grep versionName"
echo ""
echo -e "${GREEN}4. 서버 버전 API 테스트${NC}"
echo "   curl http://your-api-domain/sys/config/run/info"
echo ""

echo -e "${BLUE}╔══════════════════════════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║     배포 및 테스트 준비 완료                                ║${NC}"
echo -e "${BLUE}╚══════════════════════════════════════════════════════════════╝${NC}"

