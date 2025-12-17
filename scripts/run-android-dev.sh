#!/bin/bash
# Android 앱 로컬 개발 실행 스크립트
# 사용법: ./scripts/run-android-dev.sh
# 
# 이 스크립트는 Debug 빌드로 앱을 빌드하고 에뮬레이터 또는 연결된 기기에 설치 및 실행합니다.

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 프로젝트 경로
LOCAL_PROJECT_PATH="$(cd "$(dirname "$0")/.." && pwd)"
ANDROID_APP_PATH="$LOCAL_PROJECT_PATH/android_app"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Android 앱 로컬 개발 실행${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Android 앱 디렉토리 확인
if [ ! -d "$ANDROID_APP_PATH" ]; then
    echo -e "${RED}오류: Android 앱 디렉토리를 찾을 수 없습니다: $ANDROID_APP_PATH${NC}"
    exit 1
fi

# Gradle wrapper 실행 권한 확인
if [ ! -x "$ANDROID_APP_PATH/gradlew" ]; then
    echo -e "${YELLOW}Gradle wrapper에 실행 권한 부여 중...${NC}"
    chmod +x "$ANDROID_APP_PATH/gradlew"
fi

cd "$ANDROID_APP_PATH"

# Android SDK 경로 확인
if [ ! -f "local.properties" ]; then
    echo -e "${RED}오류: local.properties 파일을 찾을 수 없습니다.${NC}"
    echo "Android Studio에서 프로젝트를 한 번 열어서 local.properties를 생성하세요."
    exit 1
fi

# 연결된 기기 확인
echo -e "${YELLOW}[1/3] 연결된 기기 확인 중...${NC}"
DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l | tr -d ' ')

if [ "$DEVICES" -eq "0" ]; then
    echo -e "${YELLOW}연결된 기기가 없습니다. 에뮬레이터를 시작하거나 기기를 연결하세요.${NC}"
    echo ""
    echo -e "${BLUE}에뮬레이터 시작 방법:${NC}"
    echo "  1. Android Studio 실행"
    echo "  2. Tools > Device Manager > 에뮬레이터 선택 > 실행"
    echo ""
    echo -e "${BLUE}또는 명령어로:${NC}"
    echo "  emulator -avd <AVD_NAME> &"
    echo ""
    read -p "에뮬레이터가 시작될 때까지 기다린 후 Enter를 누르세요..."
    
    # 다시 확인
    DEVICES=$(adb devices | grep -v "List" | grep "device$" | wc -l | tr -d ' ')
    if [ "$DEVICES" -eq "0" ]; then
        echo -e "${RED}오류: 여전히 연결된 기기가 없습니다.${NC}"
        exit 1
    fi
fi

echo -e "${GREEN}연결된 기기 발견!${NC}"
adb devices | grep -v "List" | grep "device$"
echo ""

# Debug 빌드
echo -e "${YELLOW}[2/3] Debug 빌드 중...${NC}"
echo -e "${BLUE}빌드 타입: Debug (IS_PRODUCTION = false)${NC}"
echo ""

./gradlew assembleDebug

if [ $? -ne 0 ]; then
    echo -e "${RED}오류: 빌드 실패${NC}"
    exit 1
fi

echo -e "${GREEN}빌드 완료!${NC}"
echo ""

# 앱 설치 및 실행
echo -e "${YELLOW}[3/3] 앱 설치 및 실행 중...${NC}"

# 기존 앱 제거 (선택사항)
read -p "기존 앱을 제거하고 새로 설치하시겠습니까? (y/N): " -n 1 -r
echo ""
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo -e "${YELLOW}기존 앱 제거 중...${NC}"
    adb uninstall com.torocus23 2>/dev/null || true
fi

# 앱 설치
./gradlew installDebug

if [ $? -ne 0 ]; then
    echo -e "${RED}오류: 앱 설치 실패${NC}"
    exit 1
fi

echo -e "${GREEN}앱 설치 완료!${NC}"

# 앱 실행
echo -e "${YELLOW}앱 실행 중...${NC}"
adb shell am start -n com.torocus23/.activitys.SplashActivity

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}실행 완료!${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""
echo -e "${BLUE}빌드 정보:${NC}"
echo "  - 빌드 타입: Debug"
echo "  - IS_PRODUCTION: false (개발 모드)"
echo "  - 서버 URL: http://13.213.54.140:9000/"
echo ""
echo -e "${BLUE}유용한 명령어:${NC}"
echo "  - 로그 확인: adb logcat | grep -i torocus"
echo "  - 앱 재시작: adb shell am start -n com.torocus23/.activitys.SplashActivity"
echo "  - 앱 제거: adb uninstall com.torocus23"
echo ""



