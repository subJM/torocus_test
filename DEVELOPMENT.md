# 👨‍💻 개발 시작 가이드


## 📚 목차

- [개발 환경 준비](#개발-환경-준비)
- [프로젝트 설정](#프로젝트-설정)
- [로컬 개발 환경 구축](#로컬-개발-환경-구축)
- [개발 워크플로우](#개발-워크플로우)
- [코드 구조 이해하기](#코드-구조-이해하기)
- [자주 묻는 질문](#자주-묻는-질문)

---

## 개발 환경 준비

### 필수 소프트웨어 설치

#### 1. Git
```bash
# macOS
brew install git

# Ubuntu
sudo apt install git

# Windows
# https://git-scm.com/download/win 에서 다운로드
```

#### 2. Java Development Kit (JDK 17)
```bash
# macOS
brew install openjdk@17

# Ubuntu
sudo apt install openjdk-17-jdk

# Windows
# https://adoptium.net/ 에서 다운로드
```

설치 확인:
```bash
java -version
# 출력: openjdk version "17.0.x"
```

#### 3. Node.js 및 npm
```bash
# macOS
brew install node@16

# Ubuntu
curl -fsSL https://deb.nodesource.com/setup_16.x | sudo -E bash -
sudo apt install -y nodejs

# Windows
# https://nodejs.org/ 에서 다운로드
```

설치 확인:
```bash
node -v  # v16.x.x
npm -v   # 7.x.x 이상
```

#### 4. Docker 및 Docker Compose
```bash
# macOS
brew install docker docker-compose

# Ubuntu
sudo apt update
sudo apt install docker.io docker-compose

# Windows
# https://www.docker.com/products/docker-desktop 에서 다운로드
```

설치 확인:
```bash
docker --version
docker compose version
```

#### 5. Android Studio (Android 개발 시)
- https://developer.android.com/studio 에서 다운로드
- Android SDK 30+ 설치 필수

---

## 프로젝트 설정

### 1. 저장소 클론
```bash
git clone <repository-url>
cd CNM_v1.1.1_0.1
```

### 2. IDE 설정

#### IntelliJ IDEA (Backend 개발)
1. `File` → `Open` → `torocus_backend` 선택
2. Maven 프로젝트로 인식됨
3. JDK 17 설정 확인: `File` → `Project Structure` → `Project SDK`

#### VS Code (Frontend 개발)
1. `File` → `Open Folder` → `torocus_frontend` 선택
2. 확장 프로그램 설치:
   - Vetur (Vue.js 지원)
   - ESLint
   - Prettier

#### Android Studio (Android 개발)
1. `File` → `Open` → `android_app` 선택
2. Gradle Sync 자동 실행
3. SDK 경로 확인: `File` → `Project Structure` → `SDK Location`

---

## 로컬 개발 환경 구축

### 옵션 1: Docker를 사용한 전체 스택 실행 (권장)

가장 빠르고 쉬운 방법입니다.

```bash
# 프로젝트 루트에서
docker compose up -d

# 서비스 확인
docker compose ps

# 로그 확인
docker compose logs -f
```

**장점**:
- 모든 서비스가 자동으로 설정됨
- 데이터베이스 초기화 자동 실행
- 프로덕션 환경과 동일한 설정

**단점**:
- Docker 리소스 사용
- 코드 수정 시 재빌드 필요

### 옵션 2: 로컬 개발 환경 (개발 시 권장)

개별 서비스를 로컬에서 실행하여 빠른 개발이 가능합니다.

#### Step 1: MySQL 및 Redis 실행
```bash
# MySQL
docker run -d --name mysql-dev \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=torocus \
  -p 3306:3306 \
  mysql:8.0

# Redis
docker run -d --name redis-dev \
  -p 6379:6379 \
  redis:7-alpine
```

#### Step 2: 데이터베이스 초기화
```bash
# MySQL 접속
docker exec -it mysql-dev mysql -uroot -proot123

# 또는 로컬 MySQL 사용 시
mysql -uroot -proot123

# 데이터베이스 생성 및 스키마 실행
CREATE DATABASE IF NOT EXISTS torocus CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE torocus;
SOURCE sql/init/00_schema.sql;
SOURCE sql/sys_config.sql;
```

#### Step 3: Backend 서버 실행

**앱 서버 (포트 9001)**
```bash
cd torocus_backend

# 의존성 다운로드
./mvnw dependency:resolve

# 앱 서버 실행
cd torocus-starter-app
../mvnw spring-boot:run
```

**관리자 서버 (포트 8002)**
```bash
cd torocus_backend/torocus-starter-admin
../../mvnw spring-boot:run
```

**설정 파일 확인**:
- `torocus-starter-app/src/main/resources/application.yml`
- `torocus-starter-admin/src/main/resources/application.yml`

로컬 개발을 위해 다음 설정을 확인하세요:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/torocus
    username: root
    password: root123
  redis:
    host: localhost
    port: 6379
```

#### Step 4: Frontend 개발 서버 실행
```bash
cd torocus_frontend

# 의존성 설치 (최초 1회)
npm install

# 개발 서버 실행 (포트 8080)
npm run dev
```

브라우저에서 `http://localhost:8080` 접속

#### Step 5: Android 앱 실행

1. Android Studio에서 프로젝트 열기
2. `local.properties` 파일 확인/생성:
```properties
sdk.dir=/Users/your-username/Library/Android/sdk
```

3. API Base URL 설정 확인:
   - 파일 위치: `android_app/app/src/main/java/com/torocus23/base/BaseUrl.java`
   - 로컬 개발: `http://10.0.2.2:9001` (에뮬레이터)
   - 실제 기기: `http://your-computer-ip:9001`

4. 앱 실행: `Run` 버튼 클릭 또는 `Shift+F10`

---

## 개발 워크플로우

### 1. 새 기능 개발

```bash
# 메인 브랜치에서 최신 코드 가져오기
git checkout main
git pull origin main

# 새 기능 브랜치 생성
git checkout -b feature/your-feature-name

# 개발 작업 수행
# ...

# 변경사항 커밋
git add .
git commit -m "feat: your feature description"

# 원격 저장소에 푸시
git push origin feature/your-feature-name
```

### 2. 버그 수정

```bash
# 버그 수정 브랜치 생성
git checkout -b fix/bug-description

# 수정 작업
# ...

# 커밋 및 푸시
git add .
git commit -m "fix: bug description"
git push origin fix/bug-description
```

### 3. 코드 스타일

#### Backend (Java)
- Google Java Style Guide 준수
- IntelliJ IDEA의 Code Style 설정 사용

#### Frontend (TypeScript/Vue)
```bash
# ESLint 실행
cd torocus_frontend
npm run lint

# 자동 수정
npm run lint -- --fix
```

#### Android (Java)
- Android Code Style Guide 준수
- Android Studio의 기본 포맷팅 사용

---

## 코드 구조 이해하기

### Backend 아키텍처

```
torocus_backend/
├── torocus-common/          # 공통 유틸리티
│   └── src/main/java/com/brsx/torocus/common/
│       ├── utils/          # 유틸리티 클래스
│       ├── constants/      # 상수 정의
│       └── exceptions/     # 예외 클래스
│
├── torocus-persistent/     # 데이터베이스 레이어
│   └── src/main/java/com/brsx/torocus/persistent/
│       ├── mapper/         # MyBatis Mapper 인터페이스
│       └── entity/         # 엔티티 클래스
│
├── torocus-service/        # 비즈니스 로직
│   └── src/main/java/com/brsx/torocus/service/
│       ├── impl/           # 서비스 구현체
│       └── interfaces/     # 서비스 인터페이스
│
├── torocus-operator-app/   # 모바일 API
│   └── src/main/java/com/brsx/torocus/operator/app/
│       └── controller/    # REST 컨트롤러
│
└── torocus-starter-app/    # 앱 서버 진입점
    └── src/main/java/com/brsx/torocus/app/
        └── AppStart.java   # 메인 클래스
```

**주요 패키지 구조**:
- `com.brsx.torocus.common.*` - 공통 유틸리티
- `com.brsx.torocus.persistent.*` - 데이터베이스 접근
- `com.brsx.torocus.service.*` - 비즈니스 로직
- `com.brsx.torocus.operator.*` - API 컨트롤러

### Frontend 아키텍처

```
torocus_frontend/
└── src/
    ├── api/                 # API 호출 모듈
    │   └── *.ts            # API 클라이언트
    │
    ├── components/          # 재사용 가능한 컴포넌트
    │   └── *.vue
    │
    ├── views/               # 페이지 뷰
    │   └── *.vue
    │
    ├── store/               # Vuex 상태 관리
    │   ├── modules/        # 모듈별 상태
    │   └── index.ts        # 스토어 설정
    │
    ├── router/              # Vue Router 설정
    │   └── index.ts
    │
    └── main.ts              # 애플리케이션 진입점
```

### Android 아키텍처

```
android_app/app/src/main/
├── java/com/torocus23/
│   ├── activitys/          # Activity 클래스
│   ├── fragments/          # Fragment 클래스
│   ├── adapters/           # RecyclerView 어댑터
│   ├── base/               # 기본 클래스
│   │   ├── BaseActivity.java
│   │   ├── BaseFragment.java
│   │   └── MyApplication.java
│   ├── network/            # 네트워크 관련
│   │   ├── api/           # Retrofit API 인터페이스
│   │   └── retrofit/      # Retrofit 설정
│   ├── utils/              # 유틸리티 클래스
│   └── model/              # 데이터 모델
│
└── res/                    # 리소스 파일
    ├── layout/             # 레이아웃 XML
    ├── values/             # 문자열, 색상 등
    └── drawable/           # 이미지 리소스
```

---

## 자주 묻는 질문

### Q1: Backend 서버가 시작되지 않아요

**A**: 다음을 확인하세요:
1. MySQL이 실행 중인지 확인: `docker ps | grep mysql`
2. 데이터베이스가 생성되었는지 확인
3. `application.yml`의 데이터베이스 연결 정보 확인
4. 포트가 사용 중인지 확인: `lsof -i :9001`

### Q2: Frontend에서 API 호출이 실패해요

**A**: 다음을 확인하세요:
1. Backend 서버가 실행 중인지 확인
2. `vue.config.js`의 proxy 설정 확인
3. 브라우저 개발자 도구의 Network 탭에서 에러 확인
4. CORS 설정 확인

### Q3: Android 앱이 서버에 연결되지 않아요

**A**: 다음을 확인하세요:
1. **에뮬레이터 사용 시**: `BaseUrl.java`에서 `10.0.2.2` 사용
2. **실제 기기 사용 시**: 
   - 컴퓨터와 기기가 같은 WiFi 네트워크에 연결되어 있는지 확인
   - 컴퓨터의 로컬 IP 주소 확인: `ifconfig` (macOS/Linux) 또는 `ipconfig` (Windows)
   - `BaseUrl.java`에서 컴퓨터 IP 주소 사용
3. 방화벽에서 포트 9001이 열려있는지 확인

### Q4: Maven 빌드가 실패해요

**A**: 다음을 시도하세요:
```bash
cd torocus_backend
./mvnw clean
./mvnw dependency:purge-local-repository
./mvnw dependency:resolve
./mvnw clean install -DskipTests
```

### Q5: npm install이 실패해요

**A**: 다음을 시도하세요:
```bash
cd torocus_frontend
rm -rf node_modules package-lock.json
npm cache clean --force
npm install
```

### Q6: Android 빌드 오류가 발생해요

**A**: 다음을 시도하세요:
```bash
cd android_app
./gradlew clean
./gradlew --refresh-dependencies
./gradlew build
```

### Q7: 데이터베이스 마이그레이션은 어떻게 하나요?

**A**: 
1. `sql/migrations/` 디렉토리에 새 SQL 파일 생성
2. 파일명 규칙: `YYYYMMDD_description.sql`
3. MySQL에 직접 실행하거나 스크립트로 실행

### Q8: 로그는 어디서 확인하나요?

**A**:
- **Backend**: `torocus_backend/*/logs/` 또는 Docker 컨테이너 로그
- **Frontend**: 브라우저 개발자 도구 Console
- **Android**: Android Studio의 Logcat

---

## 유용한 명령어 모음

### Docker
```bash
# 컨테이너 상태 확인
docker compose ps

# 로그 확인
docker compose logs -f [service-name]

# 컨테이너 재시작
docker compose restart [service-name]

# 컨테이너 중지
docker compose down

# 볼륨까지 삭제 (주의!)
docker compose down -v
```

### Maven
```bash
# 의존성 다운로드
./mvnw dependency:resolve

# 테스트 실행
./mvnw test

# 특정 모듈만 빌드
./mvnw clean package -pl torocus-starter-app -am
```

### npm
```bash
# 개발 서버 실행
npm run dev

# 프로덕션 빌드
npm run build

# 린트 실행
npm run lint
```

### Gradle (Android)
```bash
# 클린 빌드
./gradlew clean

# Debug APK 빌드
./gradlew assembleDebug

# Release APK 빌드
./gradlew assembleRelease

# 의존성 새로고침
./gradlew --refresh-dependencies
```

---

## 다음 단계

1. ✅ 개발 환경 설정 완료
2. ✅ 로컬 개발 환경 구축 완료
3. 📖 [README.md](./README.md) 읽기
4. 📖 [문서 디렉토리](./docs/) 탐색
5. 🚀 첫 번째 기능 개발 시작!



