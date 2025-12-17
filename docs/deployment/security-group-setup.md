# AWS Security Group 설정 가이드

## 현재 문제: 외부에서 서버에 연결할 수 없음

앱에서 데이터를 불러올 수 없는 주요 원인은 **AWS Security Group에서 포트가 열려있지 않기 때문**입니다.

## 해결 방법

### 1. AWS Console에서 Security Group 설정

1. **AWS Console 접속**
   - https://console.aws.amazon.com/ec2/
   - EC2 → Instances

2. **인스턴스 선택**
   - IP 주소: `54.199.131.139`인 인스턴스 찾기
   - 인스턴스 선택 → Security 탭 클릭

3. **Security Group 편집**
   - Security Group 이름 클릭
   - Inbound rules → Edit inbound rules

4. **필수 포트 추가**

   다음 규칙들을 추가하세요:

   | Type | Protocol | Port Range | Source | Description |
   |------|----------|------------|--------|-------------|
   | Custom TCP | TCP | 9000 | 0.0.0.0/0 | Mobile Gateway |
   | HTTP | TCP | 80 | 0.0.0.0/0 | Frontend/Admin |
   | SSH | TCP | 22 | Your IP (또는 0.0.0.0/0) | SSH 접속 |
   | Custom TCP | TCP | 9001 | 0.0.0.0/0 (선택) | Backend App (직접 접근) |
   | Custom TCP | TCP | 8002 | Your IP (선택) | Backend Admin (직접 접근) |

5. **규칙 저장**
   - Save rules 클릭

### 2. AWS CLI로 설정 (대안)

```bash
# Security Group ID 확인
aws ec2 describe-instances --filters "Name=ip-address,Values=54.199.131.139" --query "Reservations[].Instances[].SecurityGroups[].GroupId" --output text

# 포트 9000 추가
aws ec2 authorize-security-group-ingress \
  --group-id sg-xxxxxxxxx \
  --protocol tcp \
  --port 9000 \
  --cidr 0.0.0.0/0

# 포트 80 추가
aws ec2 authorize-security-group-ingress \
  --group-id sg-xxxxxxxxx \
  --protocol tcp \
  --port 80 \
  --cidr 0.0.0.0/0
```

### 3. 연결 테스트

Security Group 설정 후 다음 명령어로 테스트:

```bash
# 포트 9000 테스트
curl -v http://54.199.131.139:9000/

# 포트 80 테스트
curl -v http://54.199.131.139/

# 포트 9001 테스트 (직접 접근)
curl -v http://54.199.131.139:9001/actuator/health
```

### 4. 방화벽 확인 (서버 내부)

서버 내부 방화벽도 확인하세요:

```bash
ssh -i bicbang.pem ubuntu@54.199.131.139
sudo ufw status
sudo ufw allow 9000/tcp
sudo ufw allow 80/tcp
```

## 현재 상태 확인

### 서버 내부에서 확인

```bash
# 포트 리스닝 상태
ss -tlnp | grep -E ':(9000|9001|80)'

# 컨테이너 상태
docker compose ps

# 로컬 연결 테스트
curl http://localhost:9000/
curl http://localhost:9001/actuator/health
```

### 외부에서 확인

```bash
# 외부 연결 테스트
curl -v http://54.199.131.139:9000/
curl -v http://54.199.131.139:80/
```

**연결이 타임아웃되면 Security Group 설정이 필요합니다.**

## 보안 권장 사항

- **포트 22 (SSH)**: 가능하면 특정 IP만 허용 (0.0.0.0/0 대신)
- **포트 8002 (Backend Admin)**: 관리자 IP만 허용
- **포트 9001 (Backend App)**: 내부 네트워크만 사용 (0.0.0.0/0 불필요)
- **포트 9000, 80**: 공개 접근 필요 (0.0.0.0/0 허용)

## 문제 해결 체크리스트

- [ ] AWS Security Group에서 포트 9000이 열려있는가?
- [ ] AWS Security Group에서 포트 80이 열려있는가?
- [ ] 서버 내부 방화벽(ufw)이 포트를 차단하고 있지 않은가?
- [ ] 백엔드 앱이 정상적으로 실행 중인가? (`docker compose ps`)
- [ ] Nginx가 정상적으로 실행 중인가?
- [ ] 외부에서 `curl http://54.199.131.139:9000/` 명령어가 작동하는가?
