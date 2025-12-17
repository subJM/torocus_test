#!/bin/bash
# 서버 불필요 파일 정리 스크립트
# 사용법: ./scripts/server-cleanup.sh [옵션]

set -e

# 색상 정의
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 기본 설정
DRY_RUN=false
PROJECT_DIR="${PROJECT_DIR:-/opt/torocus/app}"

# 명령줄 인자 파싱
while [[ $# -gt 0 ]]; do
  case $1 in
    --dry-run)
      DRY_RUN=true
      shift
      ;;
    --dir)
      PROJECT_DIR="$2"
      shift 2
      ;;
    --help)
      echo "사용법: $0 [옵션]"
      echo ""
      echo "옵션:"
      echo "  --dry-run        실제 삭제하지 않고 삭제할 파일만 표시"
      echo "  --dir DIR        프로젝트 디렉토리 경로 (기본값: /opt/torocus/app)"
      echo "  --help           이 도움말 표시"
      exit 0
      ;;
    *)
      echo -e "${RED}알 수 없는 옵션: $1${NC}"
      exit 1
      ;;
  esac
done

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}서버 불필요 파일 정리${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

if [ "$DRY_RUN" = true ]; then
  echo -e "${YELLOW}[DRY RUN 모드] 실제로 삭제하지 않습니다.${NC}"
  echo ""
fi

cd "$PROJECT_DIR" || exit 1

# 삭제할 항목과 크기 계산 함수
cleanup_item() {
  local pattern="$1"
  local description="$2"
  
  echo -e "${YELLOW}정리 중: $description${NC}"
  
  if [ "$DRY_RUN" = true ]; then
    # Dry run: 삭제할 파일 목록만 표시
    local count=$(find . -type f -name "$pattern" 2>/dev/null | wc -l)
    if [ "$count" -gt 0 ]; then
      local size=$(find . -type f -name "$pattern" -exec du -ch {} + 2>/dev/null | tail -1 | cut -f1)
      echo -e "  ${RED}삭제 예정: $count 개 파일 ($size)${NC}"
      find . -type f -name "$pattern" 2>/dev/null | head -10
      if [ "$count" -gt 10 ]; then
        echo -e "  ${YELLOW}... 및 $((count - 10)) 개 더${NC}"
      fi
    else
      echo -e "  ${GREEN}삭제할 파일 없음${NC}"
    fi
  else
    # 실제 삭제
    local count=$(find . -type f -name "$pattern" 2>/dev/null | wc -l)
    if [ "$count" -gt 0 ]; then
      find . -type f -name "$pattern" -delete 2>/dev/null
      echo -e "  ${GREEN}삭제 완료: $count 개 파일${NC}"
    else
      echo -e "  ${GREEN}삭제할 파일 없음${NC}"
    fi
  fi
  echo ""
}

cleanup_directory() {
  local dir="$1"
  local description="$2"
  
  echo -e "${YELLOW}정리 중: $description${NC}"
  
  if [ "$DRY_RUN" = true ]; then
    # Dry run: 삭제할 디렉토리 목록만 표시
    local count=$(find . -type d -name "$dir" 2>/dev/null | wc -l)
    if [ "$count" -gt 0 ]; then
      local size=$(find . -type d -name "$dir" -exec du -sh {} + 2>/dev/null | awk '{sum+=$1} END {print sum}' || echo "0")
      echo -e "  ${RED}삭제 예정: $count 개 디렉토리${NC}"
      find . -type d -name "$dir" 2>/dev/null | head -10
      if [ "$count" -gt 10 ]; then
        echo -e "  ${YELLOW}... 및 $((count - 10)) 개 더${NC}"
      fi
    else
      echo -e "  ${GREEN}삭제할 디렉토리 없음${NC}"
    fi
  else
    # 실제 삭제
    local count=$(find . -type d -name "$dir" 2>/dev/null | wc -l)
    if [ "$count" -gt 0 ]; then
      find . -type d -name "$dir" -exec rm -rf {} + 2>/dev/null || true
      echo -e "  ${GREEN}삭제 완료: $count 개 디렉토리${NC}"
    else
      echo -e "  ${GREEN}삭제할 디렉토리 없음${NC}"
    fi
  fi
  echo ""
}

# 1. 빌드 아티팩트 정리
echo -e "${BLUE}[1/7] 빌드 아티팩트 정리${NC}"
cleanup_directory "target" "Maven 빌드 결과물 (target/)"
cleanup_directory "build" "Android/Gradle 빌드 결과물 (build/)"
cleanup_directory "node_modules" "Node.js 의존성 (node_modules/)"
cleanup_directory "dist" "프론트엔드 빌드 결과물 (dist/)"
cleanup_directory ".gradle" "Gradle 캐시 (.gradle/)"

# 2. 로그 파일 정리
echo -e "${BLUE}[2/7] 로그 파일 정리${NC}"
cleanup_item "*.log" "로그 파일 (*.log)"
cleanup_directory "logs" "로그 디렉토리 (logs/)"

# 3. 임시 파일 정리
echo -e "${BLUE}[3/7] 임시 파일 정리${NC}"
cleanup_item "*.tmp" "임시 파일 (*.tmp)"
cleanup_item "*.cache" "캐시 파일 (*.cache)"
cleanup_item "*.swp" "Vim 스왑 파일 (*.swp)"
cleanup_item "*.swo" "Vim 백업 파일 (*.swo)"
cleanup_item "*~" "백업 파일 (*~)"
cleanup_item ".DS_Store" "macOS 시스템 파일 (.DS_Store)"

# 4. 백업 파일 정리 (30일 이상 된 파일)
echo -e "${BLUE}[4/7] 오래된 백업 파일 정리 (30일 이상)${NC}"
if [ "$DRY_RUN" = true ]; then
  local old_backups=$(find . -type f \( -name "*.tar.gz" -o -name "*.zip" -o -name "*.backup" \) -mtime +30 2>/dev/null | wc -l)
  if [ "$old_backups" -gt 0 ]; then
    echo -e "  ${RED}삭제 예정: $old_backups 개 오래된 백업 파일${NC}"
    find . -type f \( -name "*.tar.gz" -o -name "*.zip" -o -name "*.backup" \) -mtime +30 2>/dev/null | head -10
  else
    echo -e "  ${GREEN}삭제할 파일 없음${NC}"
  fi
else
  local old_backups=$(find . -type f \( -name "*.tar.gz" -o -name "*.zip" -o -name "*.backup" \) -mtime +30 2>/dev/null | wc -l)
  if [ "$old_backups" -gt 0 ]; then
    find . -type f \( -name "*.tar.gz" -o -name "*.zip" -o -name "*.backup" \) -mtime +30 -delete 2>/dev/null
    echo -e "  ${GREEN}삭제 완료: $old_backups 개 오래된 백업 파일${NC}"
  else
    echo -e "  ${GREEN}삭제할 파일 없음${NC}"
  fi
fi
echo ""

# 5. Docker 정리
echo -e "${BLUE}[5/7] Docker 정리${NC}"
if [ "$DRY_RUN" = true ]; then
  echo -e "  ${YELLOW}다음 명령어를 실행할 예정:${NC}"
  echo "    docker system prune -f"
  echo "    docker image prune -f"
else
  echo -e "  ${YELLOW}사용하지 않는 Docker 리소스 정리 중...${NC}"
  docker system prune -f > /dev/null 2>&1 || echo -e "  ${RED}Docker 명령 실행 실패 (Docker가 설치되어 있지 않을 수 있음)${NC}"
  docker image prune -f > /dev/null 2>&1 || true
  echo -e "  ${GREEN}Docker 정리 완료${NC}"
fi
echo ""

# 6. 디스크 사용량 확인
echo -e "${BLUE}[6/7] 디스크 사용량 확인${NC}"
df -h . | tail -1 | awk '{print "  현재 디스크 사용량: " $3 " / " $2 " (" $5 " 사용 중)"}'
echo ""

# 7. 최종 요약
echo -e "${BLUE}[7/7] 정리 완료${NC}"
echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}서버 정리 완료!${NC}"
echo -e "${GREEN}========================================${NC}"

if [ "$DRY_RUN" = true ]; then
  echo ""
  echo -e "${YELLOW}실제로 정리하려면 --dry-run 옵션 없이 실행하세요:${NC}"
  echo "  $0"
fi

