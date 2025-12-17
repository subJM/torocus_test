#!/bin/bash

# 백업 태그 생성 스크립트
# 사용법: ./scripts/create-backup-tag.sh [태그 메시지]

set -e

# 스크립트가 있는 디렉토리로 이동
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$PROJECT_ROOT"

# 커밋되지 않은 변경사항 확인
if ! git diff-index --quiet HEAD --; then
    echo "⚠️  경고: 커밋되지 않은 변경사항이 있습니다."
    echo ""
    echo "다음 중 선택하세요:"
    echo "1) 변경사항을 커밋하고 태그 생성"
    echo "2) 변경사항을 무시하고 태그만 생성"
    echo "3) 취소"
    read -p "선택 (1/2/3): " choice
    
    case $choice in
        1)
            echo ""
            read -p "커밋 메시지를 입력하세요: " commit_msg
            if [ -z "$commit_msg" ]; then
                commit_msg="백업: $(date '+%Y-%m-%d %H:%M:%S')"
            fi
            git add .
            git commit -m "$commit_msg"
            echo "✅ 변경사항이 커밋되었습니다."
            ;;
        2)
            echo "⚠️  변경사항을 무시하고 진행합니다."
            ;;
        3)
            echo "❌ 취소되었습니다."
            exit 1
            ;;
        *)
            echo "❌ 잘못된 선택입니다."
            exit 1
            ;;
    esac
fi

# 태그 메시지 입력
if [ -z "$1" ]; then
    read -p "태그 메시지를 입력하세요 (기본: 백업 태그): " tag_message
    if [ -z "$tag_message" ]; then
        tag_message="백업 태그: $(date '+%Y-%m-%d %H:%M:%S')"
    fi
else
    tag_message="$1"
fi

# 태그 이름 생성
timestamp=$(date '+%Y%m%d-%H%M%S')
tag_name="backup-$timestamp"

# 태그 생성
echo "📌 태그 생성 중: $tag_name"
git tag -a "$tag_name" -m "$tag_message"

# 현재 커밋 해시 표시
commit_hash=$(git rev-parse --short HEAD)
echo "✅ 태그가 생성되었습니다!"
echo ""
echo "태그 정보:"
echo "  이름: $tag_name"
echo "  커밋: $commit_hash"
echo "  메시지: $tag_message"
echo ""

# 원격 저장소에 푸시할지 물어보기
read -p "원격 저장소(GitHub)에 태그를 푸시하시겠습니까? (y/n): " push_choice
if [ "$push_choice" = "y" ] || [ "$push_choice" = "Y" ]; then
    echo "📤 태그 푸시 중..."
    git push origin "$tag_name"
    echo "✅ 태그가 원격 저장소에 푸시되었습니다!"
else
    echo "💡 나중에 푸시하려면: git push origin $tag_name"
fi

echo ""
echo "📋 태그로 복구하는 방법:"
echo "  git checkout $tag_name"
echo "  또는"
echo "  git reset --hard $tag_name"
echo ""
echo "📋 모든 태그 보기:"
echo "  git tag -l"







