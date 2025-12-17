#!/bin/bash
# 로컬 소스 코드를 서버에 동기화하는 스크립트
# 사용법: ./sync-to-server.sh [옵션]

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 기본 설정 (환경 변수 또는 명령줄 인자로 덮어쓸 수 있음)
SERVER_HOST="${SERVER_HOST:-13.213.54.140}"
SERVER_USER="${SERVER_USER:-ubuntu}"
SSH_KEY="${SSH_KEY:-cnm.pem}"
SERVER_PATH="${SERVER_PATH:-/opt/torocus/app}"

# 명령줄 인자 파싱
while [[ $# -gt 0 ]]; do
  case $1 in
    --host)
      SERVER_HOST="$2"
      shift 2
      ;;
    --user)
      SERVER_USER="$2"
      shift 2
      ;;
    --key)
      SSH_KEY="$2"
      shift 2
      ;;
    --path)
      SERVER_PATH="$2"
      shift 2
      ;;
    --help)
      echo "사용법: $0 [옵션]"
      echo ""
      echo "옵션:"
      echo "  --host HOST      서버 IP 주소 (기본값: 54.199.131.139)"
      echo "  --user USER      SSH 사용자명 (기본값: ubuntu)"
      echo "  --key KEY        SSH 키 파일 경로 (기본값: bicbang.pem)"
      echo "  --path PATH      서버의 프로젝트 경로 (기본값: /opt/torocus/app)"
      echo "  --help           이 도움말 표시"
      echo ""
      echo "환경 변수로도 설정 가능:"
      echo "  SERVER_HOST, SERVER_USER, SSH_KEY, SERVER_PATH"
      exit 0
      ;;
    *)
      echo -e "${RED}알 수 없는 옵션: $1${NC}"
      echo "사용법: $0 --help"
      exit 1
      ;;
  esac
done

# SSH 키 파일 확인
if [ ! -f "$SSH_KEY" ]; then
  echo -e "${RED}오류: SSH 키 파일을 찾을 수 없습니다: $SSH_KEY${NC}"
  echo "사용법: $0 --key /path/to/key.pem"
  exit 1
fi

# SSH 키 권한 확인
if [ "$(stat -c %a "$SSH_KEY" 2>/dev/null || stat -f %A "$SSH_KEY" 2>/dev/null)" != "600" ]; then
  echo -e "${YELLOW}경고: SSH 키 파일 권한을 600으로 설정합니다...${NC}"
  chmod 600 "$SSH_KEY"
fi

# 서버 연결 테스트
echo -e "${YELLOW}서버 연결 테스트 중...${NC}"
if ! ssh -i "$SSH_KEY" -o ConnectTimeout=5 -o StrictHostKeyChecking=no "$SERVER_USER@$SERVER_HOST" "echo '연결 성공'" > /dev/null 2>&1; then
  echo -e "${RED}오류: 서버에 연결할 수 없습니다.${NC}"
  echo "서버 정보를 확인하세요:"
  echo "  호스트: $SERVER_HOST"
  echo "  사용자: $SERVER_USER"
  echo "  키 파일: $SSH_KEY"
  exit 1
fi

echo -e "${GREEN}서버 연결 성공!${NC}"
echo ""
echo "동기화 설정:"
echo "  서버: $SERVER_USER@$SERVER_HOST"
echo "  경로: $SERVER_PATH"
echo "  키 파일: $SSH_KEY"
echo ""

# 확인 프롬프트
read -p "계속하시겠습니까? (y/N): " -n 1 -r
echo
if [[ ! $REPLY =~ ^[Yy]$ ]]; then
  echo "동기화가 취소되었습니다."
  exit 0
fi

# rsync를 사용한 동기화
echo -e "${YELLOW}파일 동기화 중...${NC}"

# .gitignore 기반 제외 목록 생성
EXCLUDE_FILE=$(mktemp)
cat > "$EXCLUDE_FILE" << 'EOF'
# .gitignore 기반 제외 목록
.env
*.log
logs/
target/
build/
node_modules/
dist/
.idea/
.vscode/
.DS_Store
*.iml
*.pem
*.key
*.jks
*.keystore
backups/
*.tar.gz
*.zip
!release_packages/*.tar.gz
!release_packages/*.txt
# 문서 및 스크립트 파일 제외 (서버에서 불필요)
*.md
docs/
scripts/
sync-to-server.sh
# deploy.sh와 start.sh는 서버에서 필요하므로 제외하지 않음
!deploy.sh
!start.sh
# Android 앱 소스 코드 제외 (로컬에서만 빌드, 서버에는 APK만 필요)
android_app/
!android_app/app/build/outputs/apk/release/*.apk
EOF

# rsync 실행
rsync -avz \
  --delete \
  --exclude-from="$EXCLUDE_FILE" \
  --exclude=".git/" \
  -e "ssh -i $SSH_KEY -o StrictHostKeyChecking=no" \
  ./ "$SERVER_USER@$SERVER_HOST:$SERVER_PATH/"

# 임시 파일 삭제
rm -f "$EXCLUDE_FILE"

echo ""
echo -e "${GREEN}동기화 완료!${NC}"
echo ""
echo "다음 단계:"
echo "  1. 서버에 SSH 접속: ssh -i $SSH_KEY $SERVER_USER@$SERVER_HOST"
echo "  2. 프로젝트 디렉토리로 이동: cd $SERVER_PATH"
echo "  3. 배포 실행: ./deploy.sh"

