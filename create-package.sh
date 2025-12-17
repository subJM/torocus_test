#!/usr/bin/env bash
set -euo pipefail

# =============================================================================
# CNM v1.1.1.0.1 - 전달 패키지 생성 스크립트
# =============================================================================

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"

PACKAGE_NAME="CNM_v1.1.1_0.1_source_package"
PACKAGE_DIR="release_packages"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
FINAL_PACKAGE_NAME="${PACKAGE_NAME}_${TIMESTAMP}"

echo "📦 전달 패키지 생성 중..."
echo ""

# 패키지 디렉토리 생성
mkdir -p "$PACKAGE_DIR"

# 임시 디렉토리 생성
TEMP_DIR=$(mktemp -d)
PACKAGE_TEMP_DIR="$TEMP_DIR/$PACKAGE_NAME"
mkdir -p "$PACKAGE_TEMP_DIR"

echo "📋 제외할 파일 목록 생성 중..."

# .gitignore 기반으로 제외 패턴 생성
EXCLUDE_PATTERNS=(
    # 환경 변수 및 비밀번호
    "--exclude=.env"
    "--exclude=*.env.local"
    "--exclude=.passwords_*.txt"
    
    # 빌드 결과물
    "--exclude=android_app/app/build"
    "--exclude=android_app/imageselector/build"
    "--exclude=android_app/zxing-lib/build"
    "--exclude=android_app/app/release"
    "--exclude=android_app/.gradle"
    "--exclude=android_app/app/.cxx"
    "--exclude=torocus_backend/*/target"
    "--exclude=torocus_frontend/dist"
    "--exclude=torocus_frontend/node_modules"
    "--exclude=torocus_frontend/.cache"
    
    # IDE 설정
    "--exclude=*.iml"
    "--exclude=.idea"
    "--exclude=.vscode"
    
    # 로컬 설정
    "--exclude=android_app/local.properties"
    "--exclude=*.local.properties"
    
    # 백업 및 압축 파일
    "--exclude=backups"
    "--exclude=*.tar.gz"
    "--exclude=*.zip"
    "--exclude=*.rar"
    
    # 로그 파일
    "--exclude=*.log"
    "--exclude=logs"
    
    # 키 파일 (보안 - 실제 키는 제외)
    "--exclude=*.jks"
    "--exclude=*.keystore"
    "--exclude=*.pem"
    "--exclude=*.key"
    
    # OS 파일
    "--exclude=.DS_Store"
    "--exclude=.DS_Store?"
    "--exclude=._*"
    "--exclude=.Spotlight-V100"
    "--exclude=.Trashes"
    "--exclude=Thumbs.db"
    "--exclude=Desktop.ini"
    
    # 임시 파일
    "--exclude=*.tmp"
    "--exclude=*.temp"
    "--exclude=*.bak"
    "--exclude=*.backup"
    "--exclude=*.orig"
    
    # Git 관련
    "--exclude=.git"
    "--exclude=.gitignore"
    
    # 패키지 디렉토리 자체 제외
    "--exclude=release_packages"
    
    # 스크립트 임시 파일
    "--exclude=create-package.sh"
)

echo "📁 파일 복사 중..."

# rsync를 사용하여 파일 복사 (제외 패턴 적용)
if command -v rsync &> /dev/null; then
    rsync -av \
        --exclude='.git' \
        --exclude='.env' \
        --exclude='*.env.local' \
        --exclude='.passwords_*.txt' \
        --exclude='android_app/app/build' \
        --exclude='android_app/imageselector/build' \
        --exclude='android_app/zxing-lib/build' \
        --exclude='android_app/app/release' \
        --exclude='android_app/.gradle' \
        --exclude='android_app/app/.cxx' \
        --exclude='torocus_backend/*/target' \
        --exclude='torocus_frontend/dist' \
        --exclude='torocus_frontend/node_modules' \
        --exclude='torocus_frontend/.cache' \
        --exclude='*.iml' \
        --exclude='.idea' \
        --exclude='.vscode' \
        --exclude='android_app/local.properties' \
        --exclude='backups' \
        --exclude='*.log' \
        --exclude='logs' \
        --exclude='*.jks' \
        --exclude='*.keystore' \
        --exclude='.DS_Store' \
        --exclude='*.tmp' \
        --exclude='release_packages' \
        --exclude='create-package.sh' \
        "$ROOT_DIR/" "$PACKAGE_TEMP_DIR/"
else
    # rsync가 없으면 tar를 사용
    echo "⚠️  rsync를 찾을 수 없습니다. tar를 사용합니다."
    cd "$ROOT_DIR"
    tar --exclude='.git' \
        --exclude='.env' \
        --exclude='*.env.local' \
        --exclude='.passwords_*.txt' \
        --exclude='android_app/app/build' \
        --exclude='android_app/imageselector/build' \
        --exclude='android_app/zxing-lib/build' \
        --exclude='android_app/app/release' \
        --exclude='android_app/.gradle' \
        --exclude='android_app/app/.cxx' \
        --exclude='torocus_backend/*/target' \
        --exclude='torocus_frontend/dist' \
        --exclude='torocus_frontend/node_modules' \
        --exclude='torocus_frontend/.cache' \
        --exclude='*.iml' \
        --exclude='.idea' \
        --exclude='.vscode' \
        --exclude='android_app/local.properties' \
        --exclude='backups' \
        --exclude='*.log' \
        --exclude='logs' \
        --exclude='*.jks' \
        --exclude='*.keystore' \
        --exclude='.DS_Store' \
        --exclude='*.tmp' \
        --exclude='release_packages' \
        --exclude='create-package.sh' \
        -cf - . | (cd "$TEMP_DIR" && tar -xf -)
fi

# 패키지 정보 파일 생성
cat > "$PACKAGE_TEMP_DIR/PACKAGE_INFO.txt" <<EOF
=============================================================================
CNM v1.1.1.0.1 - 소스 패키지 정보
=============================================================================

생성 일시: $(date)
프로젝트 버전: 1.1.1.0.1
프로젝트 이름: Torocus (BIC BANG)

=============================================================================
포함 내용
=============================================================================

✅ 소스 코드
   - Android 앱 (android_app/)
   - Backend 서버 (torocus_backend/)
   - Frontend 관리자 패널 (torocus_frontend/)

✅ 설정 파일
   - Docker 설정 (docker-compose.yml)
   - 빌드 설정 파일들

✅ 문서
   - README.md (프로젝트 개요)
   - DEVELOPMENT.md (개발 시작 가이드)
   - docs/ (상세 문서)

✅ 스크립트
   - 배포 스크립트 (scripts/)
   - 시작 스크립트 (start.sh, deploy.sh)

✅ 데이터베이스 스키마
   - SQL 스크립트 (sql/)

=============================================================================
제외된 내용
=============================================================================

❌ 빌드 산출물 (build/, target/, dist/)
❌ 의존성 디렉토리 (node_modules/)
❌ 환경 변수 파일 (.env)
❌ 보안 관련 파일 (*.jks, *.keystore)
❌ IDE 설정 파일 (*.iml, .idea/, .vscode/)
❌ 로그 파일 (*.log)
❌ OS 파일 (.DS_Store 등)

=============================================================================
시작하기
=============================================================================

1. README.md 파일을 먼저 읽어보세요.
2. DEVELOPMENT.md 파일을 참고하여 개발 환경을 설정하세요.
3. 각 모듈의 빌드 가이드는 README.md에 있습니다.

=============================================================================
주의사항
=============================================================================

⚠️  이 패키지에는 실제 키 파일(.jks)이 포함되어 있지 않습니다.
    Android APK 빌드를 위해서는 별도로 키 파일이 필요합니다.

⚠️  환경 변수 파일(.env)이 포함되어 있지 않습니다.
    프로덕션 배포 시 .env.template을 참고하여 생성하세요.

=============================================================================
EOF

echo "📦 압축 파일 생성 중..."

# tar.gz 파일 생성
cd "$TEMP_DIR"
tar -czf "$ROOT_DIR/$PACKAGE_DIR/${FINAL_PACKAGE_NAME}.tar.gz" "$PACKAGE_NAME"

# zip 파일도 생성 (선택사항)
if command -v zip &> /dev/null; then
    cd "$PACKAGE_TEMP_DIR"
    cd ..
    zip -r "$ROOT_DIR/$PACKAGE_DIR/${FINAL_PACKAGE_NAME}.zip" "$PACKAGE_NAME" -q
    echo "✅ ZIP 파일도 생성되었습니다: ${FINAL_PACKAGE_NAME}.zip"
fi

# 임시 디렉토리 정리
rm -rf "$TEMP_DIR"

# 파일 크기 확인
TAR_SIZE=$(du -h "$ROOT_DIR/$PACKAGE_DIR/${FINAL_PACKAGE_NAME}.tar.gz" | cut -f1)
if [ -f "$ROOT_DIR/$PACKAGE_DIR/${FINAL_PACKAGE_NAME}.zip" ]; then
    ZIP_SIZE=$(du -h "$ROOT_DIR/$PACKAGE_DIR/${FINAL_PACKAGE_NAME}.zip" | cut -f1)
fi

echo ""
echo "✅ 패키지 생성 완료!"
echo ""
echo "📦 생성된 파일:"
echo "   - $PACKAGE_DIR/${FINAL_PACKAGE_NAME}.tar.gz ($TAR_SIZE)"
if [ -f "$ROOT_DIR/$PACKAGE_DIR/${FINAL_PACKAGE_NAME}.zip" ]; then
    echo "   - $PACKAGE_DIR/${FINAL_PACKAGE_NAME}.zip ($ZIP_SIZE)"
fi
echo ""
echo "📋 패키지 위치: $ROOT_DIR/$PACKAGE_DIR/"
echo ""
echo "💡 패키지에는 PACKAGE_INFO.txt 파일이 포함되어 있습니다."

