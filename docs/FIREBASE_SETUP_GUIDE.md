# 🔥 Firebase 설정 및 교체 가이드

이 문서는 Firebase Cloud Messaging (FCM) 설정 확인 및 새로운 키로 교체하는 방법을 설명합니다.

## 📋 목차

- [현재 Firebase 상태 확인](#현재-firebase-상태-확인)
- [Firebase 설정 파일 위치](#firebase-설정-파일-위치)
- [새로운 Firebase 프로젝트로 교체하기](#새로운-firebase-프로젝트로-교체하기)
- [FCM Server Key 교체하기](#fcm-server-key-교체하기)
- [테스트 방법](#테스트-방법)
- [문제 해결](#문제-해결)

---

## 현재 Firebase 상태 확인

### 현재 설정된 Firebase 프로젝트 정보

**프로젝트 ID**: `torocus-c9ca0`  
**프로젝트 번호**: `1054773515321`  
**패키지명**: `com.torocus23`  
**Storage Bucket**: `torocus-c9ca0.firebasestorage.app`

### 설정 파일 위치

1. **Android 앱 설정 파일**
   - 파일: `android_app/app/google-services.json`
   - 현재 상태: ✅ 설정됨

2. **Backend FCM Server Key**
   - 환경 변수: `FCM_SERVER_KEY`
   - 설정 파일: `.env` 또는 `application-docker.yml`
   - 현재 상태: 환경 변수로 관리됨

---

## Firebase 설정 파일 위치

### Android 앱

#### 1. google-services.json
**위치**: `android_app/app/google-services.json`

**역할**: Firebase 프로젝트 설정 정보 (프로젝트 ID, API 키 등)

**현재 내용**:
```json
{
  "project_info": {
    "project_number": "1054773515321",
    "project_id": "torocus-c9ca0",
    "storage_bucket": "torocus-c9ca0.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:1054773515321:android:247a70389035731fa229e8",
        "android_client_info": {
          "package_name": "com.torocus23"
        }
      },
      "api_key": [
        {
          "current_key": "AIzaSyBsJjUNH-snf1mluD_nQCMJDwja_qK601I"
        }
      ]
    }
  ]
}
```

#### 2. build.gradle
**위치**: `android_app/app/build.gradle`

**역할**: Google Services 플러그인 적용

**현재 설정**:
```gradle
apply plugin: 'com.google.gms.google-services'
```

**위치**: `android_app/build.gradle`

**의존성**:
```gradle
classpath 'com.google.gms:google-services:4.3.5'
```

#### 3. AndroidManifest.xml
**위치**: `android_app/app/src/main/AndroidManifest.xml`

**역할**: Firebase 서비스 등록

**현재 설정**:
```xml
<service
    android:name="com.torocus23.push.TorocusFirebaseMsgService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>

<service
    android:name="com.torocus23.push.TorocusFirebaseInstanceIdService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
```

### Backend

#### 1. FcmPushServiceImpl.java
**위치**: `torocus_backend/torocus-service/src/main/java/com/brsx/torocus/service/impl/FcmPushServiceImpl.java`

**역할**: FCM 푸시 알림 전송 서비스

**FCM Server Key 사용**:
```java
@Value("${fcm.server.key:}")
private String fcmServerKey;
```

#### 2. application-docker.yml
**위치**: `torocus_backend/torocus-starter-app/src/main/resources/application-docker.yml`

**역할**: FCM Server Key 설정

**현재 설정**:
```yaml
# FCM
fcm:
  server:
    key: ${FCM_SERVER_KEY:}
```

#### 3. 환경 변수 (.env)
**위치**: 프로젝트 루트의 `.env` 파일

**역할**: 프로덕션 환경에서 FCM Server Key 관리

**설정 예시**:
```bash
FCM_SERVER_KEY=your_fcm_server_key_here
```

---

## 새로운 Firebase 프로젝트로 교체하기

### Step 1: Firebase Console에서 새 프로젝트 생성

1. [Firebase Console](https://console.firebase.google.com/) 접속
2. 새 프로젝트 생성 또는 기존 프로젝트 선택
3. Android 앱 추가:
   - 패키지명: `com.torocus23` (기존과 동일해야 함)
   - 앱 닉네임: 원하는 이름 입력
4. `google-services.json` 파일 다운로드

### Step 2: Android 앱 설정 파일 교체

#### 2.1 google-services.json 교체

**위치**: `android_app/app/google-services.json`

**작업**:
1. 기존 파일 백업 (선택사항):
```bash
cp android_app/app/google-services.json android_app/app/google-services.json.backup
```

2. 새 `google-services.json` 파일로 교체:
```bash
# 새 파일을 다운로드한 위치에서
cp ~/Downloads/google-services.json android_app/app/google-services.json
```

**주의사항**:
- ✅ 패키지명이 `com.torocus23`인지 확인
- ✅ 파일이 올바른 위치에 있는지 확인 (`android_app/app/` 디렉토리)

### Step 3: FCM Server Key 가져오기

1. Firebase Console → 프로젝트 설정
2. 클라우드 메시징 탭
3. **서버 키** 또는 **Cloud Messaging API (Legacy) 서버 키** 복사

**참고**: Firebase Console UI가 변경되어 "서버 키"가 보이지 않을 수 있습니다.  
이 경우:
- 프로젝트 설정 → 서비스 계정 탭
- "새 비공개 키 만들기" 클릭하여 서비스 계정 JSON 다운로드
- 또는 Cloud Messaging API (V1) 사용 (권장)

### Step 4: Backend 환경 변수 업데이트

#### 4.1 .env 파일 수정

**위치**: 프로젝트 루트의 `.env` 파일

**작업**:
```bash
# 기존 FCM_SERVER_KEY 수정
FCM_SERVER_KEY=새로운_FCM_서버_키_여기에_입력
```

**주의사항**:
- ✅ 공백이나 따옴표 없이 직접 입력
- ✅ 환경 변수 파일 권한 설정: `chmod 600 .env`

#### 4.2 Docker Compose 사용 시

`docker-compose.yml`에서 환경 변수가 자동으로 로드됩니다:
```yaml
env_file:
  - .env
```

### Step 5: Android 앱 재빌드

#### 5.1 Gradle Sync

Android Studio에서:
1. `File` → `Sync Project with Gradle Files`
2. 또는 터미널에서:
```bash
cd android_app
./gradlew clean
```

#### 5.2 앱 재빌드

```bash
cd android_app
./gradlew assembleDebug
# 또는
./gradlew assembleRelease
```

### Step 6: Backend 서버 재시작

#### 6.1 Docker 사용 시

```bash
# Backend 앱 서버 재시작
docker compose restart backend-app

# 또는 전체 재시작
docker compose down
docker compose up -d
```

#### 6.2 로컬 개발 환경

```bash
cd torocus_backend/torocus-starter-app
../mvnw spring-boot:run
```

---

## FCM Server Key 교체하기

Android 앱의 `google-services.json`은 그대로 두고, Backend의 FCM Server Key만 교체하는 경우:

### Step 1: 새 FCM Server Key 가져오기

1. Firebase Console → 프로젝트 설정 → 클라우드 메시징
2. 서버 키 복사

### Step 2: 환경 변수 업데이트

`.env` 파일 수정:
```bash
FCM_SERVER_KEY=새로운_서버_키
```

### Step 3: Backend 재시작

```bash
docker compose restart backend-app
```

---

## 테스트 방법

### 1. Android 앱에서 FCM 토큰 확인

#### 1.1 로그 확인

Android Studio Logcat에서:
```
FCM: new token: [토큰값]
FCM: token uploaded: [응답코드]
```

#### 1.2 수동 테스트

앱 실행 후:
1. 로그인
2. Logcat에서 FCM 토큰 확인
3. 토큰이 서버에 업로드되었는지 확인

### 2. Backend에서 푸시 알림 전송 테스트

#### 2.1 API 테스트

Swagger UI 또는 Postman 사용:
```
POST http://your-domain:9001/api/push/send
Headers:
  Authorization: Bearer [토큰]
Body:
{
  "token": "FCM_토큰",
  "title": "테스트 알림",
  "body": "푸시 알림 테스트입니다"
}
```

#### 2.2 로그 확인

Backend 로그에서:
```
FCM send failed: [에러 메시지]  # 실패 시
# 또는 성공 시 응답 없음 (정상)
```

### 3. Firebase Console에서 테스트

1. Firebase Console → 클라우드 메시징
2. "새 알림 작성"
3. 알림 제목, 텍스트 입력
4. 대상: 단일 기기 → FCM 토큰 입력
5. 테스트 메시지 전송

---

## 문제 해결

### 문제 1: Android 앱에서 FCM 토큰을 받지 못함

**증상**: Logcat에 FCM 토큰이 나타나지 않음

**해결 방법**:
1. `google-services.json` 파일 위치 확인
   - 올바른 위치: `android_app/app/google-services.json`
2. 패키지명 확인
   - `google-services.json`의 `package_name`이 `com.torocus23`인지 확인
3. Gradle Sync 실행
   ```bash
   cd android_app
   ./gradlew clean
   ```
4. Google Services 플러그인 확인
   - `android_app/app/build.gradle`에 `apply plugin: 'com.google.gms.google-services'` 있는지 확인
5. Firebase 프로젝트에서 Android 앱이 등록되어 있는지 확인

### 문제 2: Backend에서 푸시 알림 전송 실패

**증상**: 로그에 "FCM send failed" 메시지

**해결 방법**:
1. FCM Server Key 확인
   ```bash
   # .env 파일 확인
   cat .env | grep FCM_SERVER_KEY
   ```
2. 환경 변수가 올바르게 로드되었는지 확인
   ```bash
   docker compose exec backend-app env | grep FCM
   ```
3. FCM Server Key가 유효한지 확인
   - Firebase Console에서 키가 활성화되어 있는지 확인
   - 키가 만료되지 않았는지 확인
4. 네트워크 연결 확인
   - `https://fcm.googleapis.com/fcm/send` 접근 가능한지 확인

### 문제 3: 푸시 알림이 도착하지 않음

**증상**: 알림이 표시되지 않음

**해결 방법**:
1. 앱이 백그라운드에 있는지 확인
   - FCM은 앱이 백그라운드일 때만 알림 표시
2. 알림 권한 확인
   - Android 13+ 에서는 알림 권한 필요
3. FCM 토큰이 서버에 등록되었는지 확인
   - 데이터베이스의 `user_device_token` 테이블 확인
4. 디바이스 토큰 확인
   - 올바른 토큰으로 전송하고 있는지 확인

### 문제 4: google-services.json 파일을 찾을 수 없음

**증상**: 빌드 에러 "File google-services.json is missing"

**해결 방법**:
1. 파일 위치 확인
   ```bash
   ls -la android_app/app/google-services.json
   ```
2. 파일이 없다면 Firebase Console에서 다시 다운로드
3. 올바른 위치에 복사
   ```bash
   cp ~/Downloads/google-services.json android_app/app/
   ```

### 문제 5: 패키지명 불일치

**증상**: Firebase에서 앱을 인식하지 못함

**해결 방법**:
1. `google-services.json`의 패키지명 확인
2. `AndroidManifest.xml`의 패키지명 확인
3. `build.gradle`의 `applicationId` 확인
4. 모두 `com.torocus23`으로 일치해야 함

---

## 체크리스트

새로운 Firebase 프로젝트로 교체할 때:

### Android 앱
- [ ] Firebase Console에서 새 프로젝트 생성
- [ ] Android 앱 추가 (패키지명: `com.torocus23`)
- [ ] `google-services.json` 다운로드
- [ ] `android_app/app/google-services.json` 교체
- [ ] Gradle Sync 실행
- [ ] 앱 재빌드
- [ ] FCM 토큰 수신 확인

### Backend
- [ ] FCM Server Key 가져오기
- [ ] `.env` 파일에 `FCM_SERVER_KEY` 설정
- [ ] Backend 서버 재시작
- [ ] 푸시 알림 전송 테스트

### 테스트
- [ ] Android 앱에서 FCM 토큰 수신 확인
- [ ] Backend에서 푸시 알림 전송 테스트
- [ ] 실제 디바이스에서 알림 수신 확인

---

## 참고 파일 위치

| 파일 | 경로 |
|------|------|
| google-services.json | `android_app/app/google-services.json` |
| FcmPushServiceImpl | `torocus_backend/torocus-service/src/main/java/com/brsx/torocus/service/impl/FcmPushServiceImpl.java` |
| application-docker.yml | `torocus_backend/torocus-starter-app/src/main/resources/application-docker.yml` |
| .env | 프로젝트 루트의 `.env` 파일 |
| AndroidManifest.xml | `android_app/app/src/main/AndroidManifest.xml` |
| build.gradle (app) | `android_app/app/build.gradle` |
| build.gradle (project) | `android_app/build.gradle` |

---

## 현재 Firebase 프로젝트 정보

**프로젝트 ID**: `torocus-c9ca0`  
**프로젝트 번호**: `1054773515321`  
**패키지명**: `com.torocus23`  
**API 키**: `AIzaSyBsJjUNH-snf1mluD_nQCMJDwja_qK601I` (google-services.json에 포함)

**주의**: 
- ⚠️ 이 정보는 공개되어 있어도 안전하지만, FCM Server Key는 절대 공개하지 마세요.
- ⚠️ FCM Server Key는 `.env` 파일에만 저장하고 Git에 커밋하지 마세요.

---

## 추가 참고사항

### Firebase Cloud Messaging API V1 사용 (권장)

현재 코드는 Legacy API를 사용하고 있습니다.  
향후 업그레이드 시 V1 API 사용을 권장합니다:

- 더 나은 보안
- 더 많은 기능
- 더 나은 에러 처리

V1 API로 업그레이드하려면 `FcmPushServiceImpl.java`를 수정해야 합니다.

### 환경 변수 보안

`.env` 파일은 절대 Git에 커밋하지 마세요:
- `.gitignore`에 포함되어 있음
- 프로덕션 환경에서는 별도로 관리
- 비밀번호 관리자 사용 권장

---

## 문의

Firebase 설정 관련 문제가 발생하면:
1. 이 문서의 [문제 해결](#문제-해결) 섹션 참고
2. Firebase Console 문서 참고
3. 이전 개발자에게 문의

