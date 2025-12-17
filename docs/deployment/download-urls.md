# Torocus 다운로드 및 접근 주소

## 서버 정보
- **서버 IP**: 54.199.131.139
- **서버 위치**: AWS EC2

---

## 📱 Android APK 다운로드

### 다운로드 URL
```
http://54.199.131.139:9000/downloads/bicbang_v3.1.10.apk
```

### APK 정보
- **파일명**: bicbang_v3.1.10.apk
- **버전**: 3.1.10
- **버전 코드**: 50
- **패키지명**: com.torocus23
- **파일 크기**: 16MB (실제 서버 파일 크기)

### 다운로드 방법
1. **모바일 브라우저에서 직접 다운로드**
   - Android 기기에서 위 URL을 브라우저에 입력
   - 다운로드 후 설치 (설정 > 보안 > 알 수 없는 소스 허용 필요)

2. **QR 코드 생성**
   - 위 URL을 QR 코드로 생성하여 사용자에게 제공

3. **웹 페이지에서 링크 제공**
   - 웹사이트에 다운로드 버튼 추가

---

## 🖥️ 어드민 패널 접근

### 어드민 주소
```
http://54.199.131.139/
```
또는
```
http://54.199.131.139:80/
```

### 어드민 API 엔드포인트
```
http://54.199.131.139:9000/admin/
```

### 접근 방법
1. 웹 브라우저에서 위 주소로 접속
2. 어드민 계정으로 로그인
3. 관리 기능 사용

---

## 📡 모바일 API 엔드포인트

### API Base URL
```
http://54.199.131.139:9000/
```

### WebSocket URL
```
ws://54.199.131.139:9000/
```

### 이미지 URL
```
http://54.199.131.139:9000
```

---

## ✅ 배포 상태

### 서버 정리 및 배포 완료
- **디스크 공간**: 88% → 87% (약 2GB 확보)
- **Docker 빌드 캐시**: 정리 완료 (약 2.4GB 확보)
- **빌드 아티팩트**: 정리 완료 (target/, build/, dist/ 등)
- **배포 상태**: ✅ 완료
- **컨테이너 상태**: 정상 실행 중
- **502 Bad Gateway 문제**: ✅ 해결 완료
- **API 연결**: ✅ 정상 작동 중

### 데이터베이스 인덱스 최적화
인덱스 최적화 SQL이 실행되었습니다. (일부 인덱스는 이미 존재할 수 있음)

### 보안 설정
- Security Group에서 다음 포트가 열려있는지 확인:
  - 22 (SSH)
  - 80 (HTTP - Frontend/Admin)
  - 443 (HTTPS - 추후 SSL 인증서 적용 시)
  - 9000 (Mobile Gateway)
  - 8002 (Backend Admin - 내부)
  - 9001 (Backend App - 내부)

---

## 🔧 문제 해결

### APK 다운로드가 안 되는 경우
1. Security Group에서 포트 9000이 열려있는지 확인
2. Nginx 설정 확인:
   ```bash
   ssh -i bicbang.pem ubuntu@54.199.131.139
   docker exec torocus-mobile-gateway nginx -t
   ```
3. 컨테이너 로그 확인:
   ```bash
   docker logs torocus-mobile-gateway
   ```

### 어드민 페이지가 안 열리는 경우
1. Frontend 서비스 상태 확인:
   ```bash
   docker compose ps frontend
   ```
2. Security Group에서 포트 80이 열려있는지 확인
3. Frontend 로그 확인:
   ```bash
   docker logs torocus-frontend
   ```

---

## 📝 참고 사항

- 모든 URL은 프로덕션 서버 IP (54.199.131.139)를 사용합니다.
- 향후 도메인을 연결하면 IP 주소 대신 도메인을 사용할 수 있습니다.
- SSL 인증서 적용 시 HTTPS로 변경됩니다.

