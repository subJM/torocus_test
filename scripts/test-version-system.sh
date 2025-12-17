#!/bin/bash
# 버전 관리 시스템 테스트 스크립트

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}버전 관리 시스템 테스트${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# 1. 버전 정보 확인
echo -e "${YELLOW}[1/5] 버전 정보 확인${NC}"
cd android_app
VERSION=$(./scripts/manage-version.sh show | grep "Version:" | awk '{print $2}')
VERSION_CODE=$(./scripts/manage-version.sh show | grep "Code:" | awk '{print $2}')
echo -e "${GREEN}✓ 현재 버전: ${VERSION} (versionCode: ${VERSION_CODE})${NC}"
cd ..
echo ""

# 2. APK 파일 확인
echo -e "${YELLOW}[2/5] APK 파일 확인${NC}"
DEBUG_APK="android_app/app/build/outputs/apk/debug/chronomancer_v${VERSION}.apk"
RELEASE_APK="android_app/app/build/outputs/apk/release/chronomancer_v${VERSION}.apk"

if [ -f "$DEBUG_APK" ]; then
    DEBUG_SIZE=$(ls -lh "$DEBUG_APK" | awk '{print $5}')
    echo -e "${GREEN}✓ Debug APK: $DEBUG_SIZE${NC}"
else
    echo -e "${RED}✗ Debug APK 없음${NC}"
fi

if [ -f "$RELEASE_APK" ]; then
    RELEASE_SIZE=$(ls -lh "$RELEASE_APK" | awk '{print $5}')
    echo -e "${GREEN}✓ Release APK: $RELEASE_SIZE${NC}"
else
    echo -e "${RED}✗ Release APK 없음${NC}"
fi
echo ""

# 3. 스크립트 실행 권한 확인
echo -e "${YELLOW}[3/5] 스크립트 실행 권한 확인${NC}"
SCRIPTS=(
    "android_app/scripts/manage-version.sh"
    "scripts/update-server-version.sh"
    "scripts/deploy-apk.sh"
)

for script in "${SCRIPTS[@]}"; do
    if [ -x "$script" ]; then
        echo -e "${GREEN}✓ $script${NC}"
    else
        echo -e "${YELLOW}⚠ $script (실행 권한 없음)${NC}"
        chmod +x "$script"
        echo -e "${GREEN}  → 실행 권한 부여 완료${NC}"
    fi
done
echo ""

# 4. 문서 확인
echo -e "${YELLOW}[4/5] 문서 확인${NC}"
DOCS=(
    "docs/VERSION_MANAGEMENT_GUIDE.md"
    "docs/DEPLOYMENT_GUIDE.md"
    "DEPLOYMENT_READY.md"
    "FINAL_CHECKLIST.md"
)

for doc in "${DOCS[@]}"; do
    if [ -f "$doc" ]; then
        echo -e "${GREEN}✓ $doc${NC}"
    else
        echo -e "${RED}✗ $doc 없음${NC}"
    fi
done
echo ""

# 5. Git 상태 확인
echo -e "${YELLOW}[5/5] Git 상태 확인${NC}"
if git diff --quiet && git diff --cached --quiet; then
    echo -e "${GREEN}✓ Git 작업 트리 깨끗함${NC}"
    COMMIT_COUNT=$(git log --oneline | wc -l | tr -d ' ')
    echo -e "${GREEN}✓ 총 커밋: ${COMMIT_COUNT}개${NC}"
else
    echo -e "${YELLOW}⚠ Git에 커밋되지 않은 변경사항 있음${NC}"
fi
echo ""

echo -e "${BLUE}========================================${NC}"
echo -e "${GREEN}테스트 완료!${NC}"
echo -e "${BLUE}========================================${NC}"

