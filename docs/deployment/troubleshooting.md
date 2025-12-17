# 문제 해결 가이드

## 앱에서 데이터를 불러올 수 없는 경우

### 1. AWS Security Group 설정 확인

외부에서 서버에 연결할 수 없는 경우, AWS Security Group에서 다음 포트가 열려있는지 확인하세요:

- **포트 9000** (Mobile Gateway): 인바운드 규칙에 추가 필요
- **포트 80** (Frontend/Admin): 인바운드 규칙에 추가 필요
- **포트 22** (SSH): 인바운드 규칙에 추가 필요

**Security Group 설정 방법**:
1. AWS Console → EC2 → Security Groups
2. 해당 인스턴스의 Security Group 선택
3. Inbound Rules → Edit inbound rules
4. 다음 규칙 추가:
   - Type: Custom TCP, Port: 9000, Source: 0.0.0.0/0
   - Type: HTTP, Port: 80, Source: 0.0.0.0/0
   - Type: SSH, Port: 22, Source: Your IP (또는 0.0.0.0/0)

### 2. 백엔드 서비스 상태 확인

```bash
ssh -i bicbang.pem ubuntu@54.199.131.139
cd /opt/torocus/app
docker compose ps
```

모든 컨테이너가 `Up` 상태인지 확인하세요. `Restarting` 상태인 경우 로그를 확인하세요:

```bash
docker logs torocus-backend-app --tail 50
docker logs torocus-backend-admin --tail 50
```

### 3. 로그 디렉토리 권한 문제

백엔드 앱이 시작되지 않는 경우, 로그 디렉토리 권한을 확인하세요:

```bash
sudo mkdir -p /www/torocus/server/logs/{app,admin,bsc}
sudo chmod -R 777 /www/torocus/server/logs
docker compose restart backend-app backend-admin backend-bsc-worker
```

### 4. 네트워크 연결 테스트

서버 내부에서 연결 테스트:

```bash
# 백엔드 앱 직접 연결
curl http://localhost:9001/actuator/health

# Mobile Gateway를 통한 연결
curl http://localhost:9000/

# 외부에서 연결 테스트 (로컬에서 실행)
curl http://54.199.131.139:9000/
```

### 5. Android 앱 설정 확인

`BaseUrl.java` 파일에서 프로덕션 URL이 올바른지 확인:

```java
private static final boolean IS_PRODUCTION = true;
private static final String PROD_BASE_URL = "http://54.199.131.139:9000/";
```

### 6. 방화벽 설정 확인

서버의 방화벽이 포트를 차단하고 있는지 확인:

```bash
sudo ufw status
sudo ufw allow 9000/tcp
sudo ufw allow 80/tcp
```

### 7. Nginx 설정 확인

Mobile Gateway의 Nginx 설정이 올바른지 확인:

```bash
docker exec torocus-mobile-gateway nginx -t
docker logs torocus-mobile-gateway
```

### 8. 데이터베이스 연결 확인

백엔드 앱이 데이터베이스에 연결할 수 있는지 확인:

```bash
docker exec torocus-mysql mysql -uroot -p"DB_ROOT_PASSWORD" -e "SELECT 1;"
```

### 9. 일반적인 해결 방법

1. **모든 컨테이너 재시작**:
   ```bash
   cd /opt/torocus/app
   docker compose restart
   ```

2. **컨테이너 로그 확인**:
   ```bash
   docker compose logs -f backend-app
   ```

3. **디스크 공간 확인**:
   ```bash
   df -h
   docker system df
   ```

4. **네트워크 연결 확인**:
   ```bash
   ping 54.199.131.139
   telnet 54.199.131.139 9000
   ```

## 현재 상태 확인 명령어

```bash
# 컨테이너 상태
docker compose ps

# 디스크 사용량
df -h

# 포트 리스닝 상태
ss -tlnp | grep -E ':(9000|9001|80)'

# 최근 로그
docker compose logs --tail 50
```

