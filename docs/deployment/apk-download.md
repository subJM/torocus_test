# APK 다운로드 및 어드민 접근 가이드

## 서버 정보

- **서버 IP**: 54.199.150.25
- **서버 위치**: AWS EC2

## APK 다운로드

### 다운로드 URL

```
http://54.199.150.25:9000/downloads/bicbang_v3.1.10.apk
```

### 다운로드 방법

1. **모바일 브라우저에서 직접 다운로드**
   - Android 기기에서 위 URL을 브라우저에 입력
   - 다운로드 후 설치 (설정 > 보안 > 알 수 없는 소스 허용 필요)

2. **QR 코드 생성**
   - 위 URL을 QR 코드로 생성하여 사용자에게 제공

3. **웹 페이지에서 링크 제공**
   - 웹사이트에 다운로드 버튼 추가

### APK 정보

- **파일명**: bicbang_v3.1.10.apk
- **버전**: 3.1.10
- **버전 코드**: 50
- **패키지명**: com.torocus23
- **파일 크기**: 약 11MB

## 어드민 패널 접근

### 어드민 주소

```
http://54.199.150.25/
```

또는

```
http://54.199.150.25:80/
```

### 접근 방법

1. 웹 브라우저에서 위 주소로 접속
2. 어드민 계정으로 로그인
3. 관리 기능 사용

### 어드민 API 엔드포인트

```
http://54.199.150.25:9000/admin/
```

## 모바일 API 엔드포인트

### API Base URL

```
http://54.199.150.25:9000/
```

### WebSocket URL

```
ws://54.199.150.25:9000/
```

## 중요 사항

### APK 재빌드 필요

현재 배포된 APK는 기존에 빌드된 것으로, 프로덕션 모드로 빌드되지 않았을 수 있습니다.

**BaseUrl.java가 프로덕션 모드로 변경되었으므로, 새로운 APK를 빌드해야 합니다:**

1. Keystore 비밀번호 확인
2. Release APK 재빌드:
   ```bash
   cd android_app
   KEYSTORE_PASSWORD=<실제_비밀번호> KEY_PASSWORD=<실제_비밀번호> KEY_ALIAS=key0 ./gradlew assembleRelease
   ```
3. 새 APK를 서버에 업로드:
   ```bash
   scp -i bicbang.pem android_app/app/build/outputs/apk/release/bicbang_v3.1.10.apk ubuntu@54.199.150.25:/opt/torocus/app/downloads/
   ```

### 보안 설정

- Security Group에서 다음 포트가 열려있는지 확인:
  - 22 (SSH)
  - 80 (HTTP - Frontend/Admin)
  - 443 (HTTPS - 추후 SSL 인증서 적용 시)
  - 9000 (Mobile Gateway)
  - 8002 (Backend Admin - 내부)
  - 9001 (Backend App - 내부)

### 향후 개선 사항

1. **SSL 인증서 적용**: Let's Encrypt를 사용하여 HTTPS 적용
2. **도메인 연결**: IP 주소 대신 도메인 사용
3. **APK 버전 관리**: 자동 업데이트 체크 기능 추가
4. **다운로드 페이지**: APK 다운로드 전용 웹 페이지 생성

## 문제 해결

### APK 다운로드가 안 되는 경우

1. Security Group에서 포트 9000이 열려있는지 확인
2. Nginx 설정 확인:
   ```bash
   ssh -i bicbang.pem ubuntu@54.199.150.25
   docker exec torocus-mobile-gateway nginx -t
   ```
3. 컨테이너 로그 확인:
   ```bash
   docker logs torocus-mobile-gateway
   ```

### 어드민 페이지가 안 열리는 경우

1. Frontend 서비스 상태 확인:
   ```bash
   docker compose -f docker-compose.prod.yml ps frontend
   ```
2. Security Group에서 포트 80이 열려있는지 확인
3. Frontend 로그 확인:
   ```bash
   docker logs torocus-frontend
   ```


