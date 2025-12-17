# Android Studio 개발 환경 설정 가이드

> 이 가이드는 Android Studio에서 Torocus 앱을 실행하고 테스트하며 수정하기 위한 설정 방법을 설명합니다.

## 📋 목차

- [사전 요구사항](#사전-요구사항)
- [Android Studio 설치](#android-studio-설치)
- [프로젝트 열기](#프로젝트-열기)
- [Gradle 동기화](#gradle-동기화)
- [에뮬레이터 설정](#에뮬레이터-설정)
- [앱 실행](#앱-실행)
- [프로덕션/개발 모드 전환](#프로덕션개발-모드-전환)
- [문제 해결](#문제-해결)

---

## 사전 요구사항

### 필수 소프트웨어

- **Android Studio**: Hedgehog (2023.2.1) 이상 권장
- **Java Development Kit (JDK)**: 17 버전
  - 현재 설정: `/Users/twinmonster/.sdkman/candidates/java/17.0.17-tem`
- **Android SDK**: API Level 35 (Android 15)
- **Gradle**: 8.7 (자동 설치됨)

### 시스템 요구사항

- **최소 RAM**: 8GB (16GB 권장)
- **디스크 공간**: 최소 10GB (SDK 및 에뮬레이터 포함)
- **인터넷 연결**: 의존성 다운로드 및 프로덕션 서버 접근 필요

### 프로젝트 정보

- **프로젝트 경로**: `android_app/`
- **패키지명**: `com.torocus23`
- **최소 SDK**: 21 (Android 5.0)
- **타겟 SDK**: 35 (Android 15)
- **앱 버전**: 3.1.10 (versionCode: 50)

---

## Android Studio 설치

### 1. Android Studio 다운로드

1. [Android Studio 공식 웹사이트](https://developer.android.com/studio) 방문
2. 운영체제에 맞는 버전 다운로드
3. 설치 프로그램 실행 및 설치 완료

### 2. 초기 설정

1. Android Studio 실행
2. **Setup Wizard**에서 다음 선택:
   - **Standard** 설치 타입 선택
   - Android SDK, Android SDK Platform, Android Virtual Device 자동 설치
3. SDK 설치 완료 대기 (시간이 걸릴 수 있음)

---

## 프로젝트 열기

### 1. 프로젝트 열기

1. Android Studio 실행
2. **File > Open** 선택
3. 프로젝트 루트의 `android_app/` 디렉토리 선택
4. **OK** 클릭

```
프로젝트 구조:
CNM_v1.1.1_0.1/
└── android_app/          ← 이 디렉토리를 선택
    ├── app/
    ├── build.gradle
    ├── settings.gradle
    └── ...
```

### 2. 프로젝트 구조 확인

프로젝트가 올바르게 열리면 다음 구조가 보여야 합니다:

- **app/**: 메인 앱 모듈
- **imageselector/**: 이미지 선택 라이브러리 모듈
- **zxing-lib/**: QR 코드 스캔 라이브러리 모듈
- **build.gradle**: 프로젝트 레벨 빌드 설정
- **settings.gradle**: 모듈 설정

---

## Gradle 동기화

### 1. 자동 동기화

프로젝트를 열면 Android Studio가 자동으로 Gradle 동기화를 제안합니다:

1. 상단에 나타나는 **"Gradle files have changed since last project sync"** 알림 확인
2. **"Sync Now"** 클릭

### 2. 수동 동기화

자동 동기화가 실행되지 않으면:

1. **File > Sync Project with Gradle Files** 선택
2. 또는 툴바의 **Sync Project** 아이콘 클릭 (🔄)

### 3. 의존성 다운로드

Gradle 동기화 중:

- 모든 의존성 라이브러리 자동 다운로드
- 프로젝트 구조 빌드
- 약 5-10분 소요 (인터넷 속도에 따라 다름)

**하단 상태바**에서 진행 상황 확인:
```
Gradle: Executing tasks... [Downloading...]
```

### 4. 동기화 완료 확인

동기화가 완료되면:

- 하단 상태바에 **"Gradle sync finished"** 표시
- 프로젝트 트리에서 모든 모듈이 정상적으로 표시됨
- 빌드 오류가 없어야 함

---

## 에뮬레이터 설정

### 1. Device Manager 열기

1. **Tools > Device Manager** 선택
2. 또는 상단 툴바의 **Device Manager** 아이콘 클릭

### 2. 가상 디바이스 생성

#### 새 디바이스 생성

1. **Create Device** 버튼 클릭
2. **Device Definition** 선택:
   - 권장: **Pixel 5** 또는 **Pixel 6**
   - 또는 원하는 디바이스 선택
3. **Next** 클릭

#### 시스템 이미지 선택

1. **System Image** 선택:
   - **API Level 33** (Android 13) 이상 권장
   - **API Level 35** (Android 15) 사용 가능
   - **x86_64** 아키텍처 선택 (Intel/AMD CPU)
   - **arm64-v8a** 아키텍처 선택 (Apple Silicon Mac)
2. **Download** 클릭 (이미지가 없는 경우)
3. 다운로드 완료 후 **Next** 클릭

#### AVD 구성

1. **AVD Name**: 원하는 이름 입력 (예: "Pixel_5_API_33")
2. **Startup orientation**: Portrait (세로) 선택
3. **Show Advanced Settings** (선택사항):
   - **RAM**: 2048 MB 이상 권장
   - **VM heap**: 512 MB
4. **Finish** 클릭

### 3. 에뮬레이터 실행

1. Device Manager에서 생성한 디바이스 선택
2. **▶️ Play** 버튼 클릭
3. 에뮬레이터 부팅 대기 (1-2분 소요)

---

## 앱 실행

### 1. 프로덕션 서버 연결 (기본 설정)

현재 프로젝트는 **프로덕션 서버**에 연결하도록 설정되어 있습니다:

- **서버 URL**: `http://13.213.54.140:9000/`
- **설정 파일**: `app/src/main/java/com/torocus23/network/BaseUrl.java`
- **현재 모드**: `IS_PRODUCTION = true`

### 2. 앱 빌드 및 실행

#### 방법 1: Run 버튼 사용

1. 상단 툴바에서 **Run** 버튼 클릭 (▶️)
2. 또는 **Shift + F10** (Windows/Linux) / **Control + R** (Mac)

#### 방법 2: 메뉴 사용

1. **Run > Run 'app'** 선택
2. 또는 **Run > Debug 'app'** (디버그 모드)

#### 방법 3: Gradle 명령어

터미널에서:
```bash
cd android_app
./gradlew installDebug
```

### 3. 디바이스 선택

앱을 실행하면 디바이스 선택 창이 나타납니다:

1. **Running Devices** 섹션에서 에뮬레이터 선택
2. 또는 실제 Android 기기 연결 시 기기 선택
3. **OK** 클릭

### 4. 앱 설치 및 실행

- Android Studio가 자동으로:
  1. 앱 빌드 (Debug 빌드)
  2. APK 설치
  3. 앱 실행

**하단 Build** 탭에서 빌드 진행 상황 확인:
```
BUILD SUCCESSFUL in 2m 30s
```

### 5. 실행 확인

에뮬레이터에서:

1. 앱이 자동으로 실행됨
2. 프로덕션 서버(`13.213.54.140:9000`)에 연결 시도
3. 로그인 화면 또는 메인 화면 표시

---

## 프로덕션/개발 모드 전환

### 프로덕션 모드 (현재 설정)

**파일**: `app/src/main/java/com/torocus23/network/BaseUrl.java`

```java
private static final boolean IS_PRODUCTION = true;  // 프로덕션 모드

// 프로덕션 서버 URL
private static final String PROD_BASE_URL = "http://13.213.54.140:9000/";
private static final String PROD_WS_URL = "ws://13.213.54.140:9000/";
private static final String PROD_IMAGE_URL = "http://13.213.54.140:9000";
```

**사용 시나리오**:
- 프로덕션 서버에서 테스트
- 실제 사용자 환경과 동일한 조건으로 테스트
- 에뮬레이터 또는 실제 기기에서 사용 가능

### 개발 모드로 전환

#### 1. BaseUrl.java 수정

```java
private static final boolean IS_PRODUCTION = false;  // 개발 모드로 변경
```

#### 2. 개발 서버 URL 설정

**에뮬레이터 사용 시**:
```java
private static final String DEV_BASE_URL = "http://10.0.2.2:9001/";
private static final String DEV_WS_URL = "ws://10.0.2.2:9001/";
private static final String DEV_IMAGE_URL = "http://10.0.2.2:8060";
```

**실제 기기 사용 시**:
1. 개발 머신의 로컬 IP 주소 확인:
   ```bash
   # Mac/Linux
   ifconfig | grep "inet "
   
   # Windows
   ipconfig
   ```
2. BaseUrl.java에서 IP 주소로 변경:
   ```java
   private static final String DEV_BASE_URL = "http://192.168.1.100:9001/";  // 실제 IP로 변경
   private static final String DEV_WS_URL = "ws://192.168.1.100:9001/";
   private static final String DEV_IMAGE_URL = "http://192.168.1.100:8060";
   ```

#### 3. 로컬 백엔드 서버 실행

개발 모드를 사용하려면 로컬에서 백엔드 서버를 실행해야 합니다:

```bash
# 프로젝트 루트에서
docker compose up backend-app
```

또는 백엔드를 직접 실행 (Spring Boot)

#### 4. 앱 재빌드

1. **Build > Rebuild Project** 선택
2. 또는 **Run > Run 'app'** 다시 실행

---

## 문제 해결

### Gradle 동기화 실패

#### 증상
```
Gradle sync failed: Connection timed out
```

#### 해결 방법

1. **인터넷 연결 확인**
   - 안정적인 인터넷 연결 필요
   - 방화벽 설정 확인

2. **Gradle Wrapper 버전 확인**
   - 파일: `gradle/wrapper/gradle-wrapper.properties`
   - 버전: `gradle-8.7-all.zip`

3. **캐시 정리**
   ```
   File > Invalidate Caches / Restart
   > Invalidate and Restart
   ```

4. **수동 Gradle 동기화**
   ```
   File > Sync Project with Gradle Files
   ```

### 빌드 실패

#### 증상
```
BUILD FAILED
```

#### 해결 방법

1. **Java 경로 확인**
   - 파일: `gradle.properties`
   - 설정: `org.gradle.java.home=/Users/twinmonster/.sdkman/candidates/java/17.0.17-tem`
   - Java 17이 해당 경로에 설치되어 있는지 확인

2. **NDK 버전 확인**
   - 파일: `app/build.gradle`
   - 설정: `ndkVersion "26.1.10909125"`
   - Android Studio에서 NDK 설치 확인:
     ```
     Tools > SDK Manager > SDK Tools > NDK (Side by side)
     ```

3. **의존성 다운로드 실패**
   - 네트워크 연결 확인
   - Maven 저장소 접근 가능 여부 확인
   - 프록시 설정 확인 (회사 네트워크인 경우)

4. **빌드 로그 확인**
   - 하단 **Build** 탭에서 상세 오류 메시지 확인
   - 빨간색 오류 메시지 클릭하여 상세 정보 확인

### 앱 실행 후 서버 연결 실패

#### 증상
- 앱이 실행되지만 서버에 연결되지 않음
- 네트워크 오류 메시지 표시

#### 해결 방법

1. **프로덕션 서버 상태 확인**
   ```bash
   curl http://13.213.54.140:9000/
   ```
   - 서버가 응답하는지 확인

2. **BaseUrl.java 설정 확인**
   - `IS_PRODUCTION` 값 확인
   - URL이 올바른지 확인

3. **에뮬레이터 네트워크 설정**
   - 에뮬레이터가 인터넷에 연결되어 있는지 확인
   - 에뮬레이터 설정에서 네트워크 확인:
     ```
     Settings > Network & Internet
     ```

4. **방화벽 설정**
   - 개발 머신의 방화벽이 포트를 차단하지 않는지 확인
   - 실제 기기 사용 시: 같은 WiFi 네트워크에 연결되어 있는지 확인

### 에뮬레이터가 느림

#### 해결 방법

1. **HAXM 설치** (Intel CPU)
   - Android Studio에서 자동 설치 제안
   - 또는 수동 설치:
     ```
     Tools > SDK Manager > SDK Tools > Intel x86 Emulator Accelerator (HAXM installer)
     ```

2. **에뮬레이터 설정 최적화**
   - RAM: 2048 MB 이상
   - Graphics: Hardware - GLES 2.0
   - Multi-core CPU: 2-4 cores

3. **Cold Boot 대신 Quick Boot 사용**
   - Device Manager에서 에뮬레이터 설정
   - **Show Advanced Settings > Quick Boot** 활성화

### APK 빌드 실패 (Release)

#### 증상
```
Execution failed for task ':app:packageRelease'
```

#### 해결 방법

1. **서명 키 확인**
   - 파일: `key/torocus_new.jks`
   - 키 파일이 존재하는지 확인

2. **환경 변수 설정**
   ```bash
   export KEYSTORE_PASSWORD=your_password
   export KEY_PASSWORD=your_password
   export KEY_ALIAS=torocus
   ```

3. **Debug 빌드로 테스트**
   - Release 빌드 대신 Debug 빌드 사용
   - Debug 빌드는 기본 서명 사용

---

## 추가 리소스

### 유용한 명령어

#### Gradle 빌드
```bash
# Debug APK 빌드
./gradlew assembleDebug

# Release APK 빌드
./gradlew assembleRelease

# 앱 설치 (에뮬레이터/기기)
./gradlew installDebug

# 프로젝트 정리
./gradlew clean
```

#### ADB 명령어
```bash
# 연결된 디바이스 확인
adb devices

# 로그 확인
adb logcat

# 앱 제거
adb uninstall com.torocus23

# APK 설치
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 프로젝트 구조

```
android_app/
├── app/                          # 메인 앱 모듈
│   ├── src/main/
│   │   ├── java/com/torocus23/   # 소스 코드
│   │   ├── res/                   # 리소스 파일
│   │   └── AndroidManifest.xml   # 앱 매니페스트
│   ├── build.gradle              # 앱 빌드 설정
│   └── google-services.json       # Firebase 설정
├── imageselector/                 # 이미지 선택 모듈
├── zxing-lib/                     # QR 코드 모듈
├── build.gradle                   # 프로젝트 빌드 설정
├── settings.gradle                # 모듈 설정
└── gradle.properties             # Gradle 속성
```

### 관련 문서

- [서버 접속 정보](../access-info.md)
- [APK 빌드 및 배포](../deployment/apk-download.md)
- [16KB 정렬 수정 가이드](./16kb-alignment-fix.md)

---

**문서 버전**: 1.0  
**최종 업데이트**: 2025-01-11  
**작성자**: Development Team






