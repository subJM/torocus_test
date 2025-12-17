#!/bin/bash

# 백업 브랜치 생성 스크립트
# 사용법: ./scripts/create-backup-branch.sh [브랜치 이름]

set -e

# 스크립트가 있는 디렉토리로 이동
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$PROJECT_ROOT"

# 현재 브랜치 확인
current_branch=$(git branch --show-current)
echo "현재 브랜치: $current_branch"
echo ""

# 커밋되지 않은 변경사항 확인
if ! git diff-index --quiet HEAD --; then
    echo "⚠️  경고: 커밋되지 않은 변경사항이 있습니다."
    echo ""
    echo "다음 중 선택하세요:"
    echo "1) 변경사항을 커밋하고 브랜치 생성"
    echo "2) 변경사항을 stash하고 브랜치 생성"
    echo "3) 변경사항을 무시하고 브랜치만 생성"
    echo "4) 취소"
    read -p "선택 (1/2/3/4): " choice
    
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
            git stash push -m "백업 브랜치 생성 전 임시 저장: $(date '+%Y-%m-%d %H:%M:%S')"
            echo "✅ 변경사항이 stash되었습니다."
            echo "💡 나중에 복구: git stash pop"
            ;;
        3)
            echo "⚠️  변경사항을 무시하고 진행합니다."
            ;;
        4)
            echo "❌ 취소되었습니다."
            exit 1
            ;;
        *)
            echo "❌ 잘못된 선택입니다."
            exit 1
            ;;
    esac
fi

# 브랜치 이름 생성
if [ -z "$1" ]; then
    timestamp=$(date '+%Y%m%d-%H%M%S')
    default_name="backup-$timestamp"
    read -p "브랜치 이름을 입력하세요 (기본: $default_name): " branch_name
    if [ -z "$branch_name" ]; then
        branch_name="$default_name"
    fi
else
    branch_name="$1"
fi

# 브랜치 이름 유효성 검사
if ! git check-ref-format --branch "$branch_name" > /dev/null 2>&1; then
    echo "❌ 잘못된 브랜치 이름입니다: $branch_name"
    exit 1
fi

# 브랜치가 이미 존재하는지 확인
if git show-ref --verify --quiet refs/heads/"$branch_name"; then
    echo "⚠️  브랜치 '$branch_name'가 이미 존재합니다."
    read -p "덮어쓰시겠습니까? (y/n): " overwrite
    if [ "$overwrite" = "y" ] || [ "$overwrite" = "Y" ]; then
        git branch -D "$branch_name"
        echo "✅ 기존 브랜치를 삭제했습니다."
    else
        echo "❌ 취소되었습니다."
        exit 1
    fi
fi

# 브랜치 생성
echo "🌿 백업 브랜치 생성 중: $branch_name"
git branch "$branch_name"

# 현재 커밋 해시 표시
commit_hash=$(git rev-parse --short HEAD)
echo "✅ 백업 브랜치가 생성되었습니다!"
echo ""
echo "브랜치 정보:"
echo "  이름: $branch_name"
echo "  커밋: $commit_hash"
echo "  기준: $current_branch"
echo ""

# 브랜치로 전환할지 물어보기
read -p "생성된 브랜치로 전환하시겠습니까? (y/n): " checkout_choice
if [ "$checkout_choice" = "y" ] || [ "$checkout_choice" = "Y" ]; then
    git checkout "$branch_name"
    echo "✅ '$branch_name' 브랜치로 전환되었습니다."
else
    echo "💡 나중에 전환하려면: git checkout $branch_name"
fi

# 원격 저장소에 푸시할지 물어보기
read -p "원격 저장소(GitHub)에 브랜치를 푸시하시겠습니까? (y/n): " push_choice
if [ "$push_choice" = "y" ] || [ "$push_choice" = "Y" ]; then
    echo "📤 브랜치 푸시 중..."
    git push origin "$branch_name"
    echo "✅ 브랜치가 원격 저장소에 푸시되었습니다!"
else
    echo "💡 나중에 푸시하려면: git push origin $branch_name"
fi

echo ""
echo "📋 브랜치로 전환하는 방법:"
echo "  git checkout $branch_name"
echo ""
echo "📋 모든 브랜치 보기:"
echo "  git branch -a"
echo ""
echo "📋 백업 브랜치에서 main으로 복구:"
echo "  git checkout main"
echo "  git merge $branch_name"







