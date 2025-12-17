#!/bin/bash

# Version Management Script
# Usage: ./manage-version.sh [command] [options]
# Commands:
#   show      - Show current version
#   patch     - Increment patch version (1.0.0 -> 1.0.1)
#   minor     - Increment minor version (1.0.0 -> 1.1.0)
#   major     - Increment major version (1.0.0 -> 2.0.0)
#   set       - Set version manually (e.g., ./manage-version.sh set 1.2.3)
#   reset     - Reset to initial version (1.0.0)

VERSION_FILE="../version.properties"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VERSION_FILE_PATH="$SCRIPT_DIR/$VERSION_FILE"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to read version from properties file
read_version() {
    if [ ! -f "$VERSION_FILE_PATH" ]; then
        echo "1.0.0"
        return
    fi
    
    VERSION_NAME=$(grep "^VERSION_NAME=" "$VERSION_FILE_PATH" | cut -d'=' -f2)
    VERSION_CODE=$(grep "^VERSION_CODE=" "$VERSION_FILE_PATH" | cut -d'=' -f2)
    
    echo "$VERSION_NAME"
}

# Function to read version code
read_version_code() {
    if [ ! -f "$VERSION_FILE_PATH" ]; then
        echo "1"
        return
    fi
    
    VERSION_CODE=$(grep "^VERSION_CODE=" "$VERSION_FILE_PATH" | cut -d'=' -f2)
    echo "$VERSION_CODE"
}

# Function to write version to properties file
write_version() {
    local version_name=$1
    local version_code=$2
    
    cat > "$VERSION_FILE_PATH" << EOF
# Version Management Properties
# This file is automatically managed by version-manager.gradle
# Do not edit manually unless you know what you're doing

VERSION_NAME=${version_name}
VERSION_CODE=${version_code}
EOF
}

# Function to increment patch version
increment_patch() {
    local current_version=$(read_version)
    local major=$(echo $current_version | cut -d'.' -f1)
    local minor=$(echo $current_version | cut -d'.' -f2)
    local patch=$(echo $current_version | cut -d'.' -f3)
    
    patch=$((patch + 1))
    local new_version="${major}.${minor}.${patch}"
    local new_code=$(($(read_version_code) + 1))
    
    write_version "$new_version" "$new_code"
    echo -e "${GREEN}Version updated: ${current_version} -> ${new_version}${NC}"
    echo -e "${GREEN}Version Code: ${new_code}${NC}"
}

# Function to increment minor version
increment_minor() {
    local current_version=$(read_version)
    local major=$(echo $current_version | cut -d'.' -f1)
    local minor=$(echo $current_version | cut -d'.' -f2)
    local patch=0
    
    minor=$((minor + 1))
    local new_version="${major}.${minor}.${patch}"
    local new_code=$(($(read_version_code) + 1))
    
    write_version "$new_version" "$new_code"
    echo -e "${GREEN}Version updated: ${current_version} -> ${new_version}${NC}"
    echo -e "${GREEN}Version Code: ${new_code}${NC}"
}

# Function to increment major version
increment_major() {
    local current_version=$(read_version)
    local major=$(echo $current_version | cut -d'.' -f1)
    local minor=0
    local patch=0
    
    major=$((major + 1))
    local new_version="${major}.${minor}.${patch}"
    local new_code=$(($(read_version_code) + 1))
    
    write_version "$new_version" "$new_code"
    echo -e "${GREEN}Version updated: ${current_version} -> ${new_version}${NC}"
    echo -e "${GREEN}Version Code: ${new_code}${NC}"
}

# Function to set version manually
set_version() {
    local new_version=$1
    
    # Validate version format (MAJOR.MINOR.PATCH)
    if [[ ! $new_version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        echo -e "${RED}Error: Invalid version format. Use MAJOR.MINOR.PATCH (e.g., 1.0.0)${NC}"
        exit 1
    fi
    
    local new_code=$(($(read_version_code) + 1))
    local current_version=$(read_version)
    
    write_version "$new_version" "$new_code"
    echo -e "${GREEN}Version set: ${current_version} -> ${new_version}${NC}"
    echo -e "${GREEN}Version Code: ${new_code}${NC}"
}

# Function to reset version
reset_version() {
    write_version "1.0.0" "1"
    echo -e "${GREEN}Version reset to 1.0.0${NC}"
    echo -e "${GREEN}Version Code reset to 1${NC}"
}

# Function to show current version
show_version() {
    local version=$(read_version)
    local code=$(read_version_code)
    echo -e "${YELLOW}Current Version: ${version}${NC}"
    echo -e "${YELLOW}Version Code: ${code}${NC}"
}

# Main script logic
case "$1" in
    show)
        show_version
        ;;
    patch)
        increment_patch
        ;;
    minor)
        increment_minor
        ;;
    major)
        increment_major
        ;;
    set)
        if [ -z "$2" ]; then
            echo -e "${RED}Error: Version required. Usage: ./manage-version.sh set 1.2.3${NC}"
            exit 1
        fi
        set_version "$2"
        ;;
    reset)
        reset_version
        ;;
    *)
        echo "Version Management Script"
        echo ""
        echo "Usage: $0 [command] [options]"
        echo ""
        echo "Commands:"
        echo "  show      Show current version"
        echo "  patch     Increment patch version (1.0.0 -> 1.0.1)"
        echo "  minor     Increment minor version (1.0.0 -> 1.1.0)"
        echo "  major     Increment major version (1.0.0 -> 2.0.0)"
        echo "  set VER   Set version manually (e.g., set 1.2.3)"
        echo "  reset     Reset to initial version (1.0.0)"
        echo ""
        echo "Examples:"
        echo "  $0 show"
        echo "  $0 patch"
        echo "  $0 set 2.0.0"
        exit 1
        ;;
esac

