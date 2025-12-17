# 쿼리 최적화 가이드

## 개요

이 문서는 Torocus 프로젝트의 데이터베이스 쿼리 최적화 가이드를 제공합니다.

## 1. N+1 쿼리 문제 해결

### 1.1 문제점

N+1 쿼리 문제는 하나의 쿼리로 N개의 레코드를 가져온 후, 각 레코드에 대해 추가 쿼리를 실행하는 문제입니다.

### 1.2 해결 방법

#### UserServiceImpl.getByMap()

**현재 문제**: 사용자 목록 조회 시 각 사용자에 대한 추가 정보를 별도 쿼리로 조회할 수 있음

**해결책**: 
- JOIN을 사용하여 한 번의 쿼리로 필요한 모든 데이터를 가져오기
- MyBatis의 `<collection>` 태그를 사용하여 연관 데이터를 한 번에 로드

#### ChatConversationRepository.findByUser()

**현재 상태**: 이미 JOIN을 사용하여 최적화되어 있음
```sql
SELECT c.id, c.type, c.title, c.avatar_url, c.created_by, c.created_at, c.updated_at 
FROM chat_conversation c JOIN chat_conversation_member m ON c.id = m.conversation_id 
WHERE m.user_id = :userId ORDER BY c.updated_at DESC
```

**추가 최적화**: 멤버 정보가 필요한 경우 추가 JOIN 고려

## 2. 느린 쿼리 최적화

### 2.1 selectUserGrams 쿼리

**현재 쿼리**:
```sql
SELECT t1.num1 + t2.num2 + t3.num3
FROM (SELECT COUNT(DISTINCT id) num1 FROM out_game_ogl_bill WHERE user_id = #{id}) AS t1
     JOIN (SELECT COUNT(DISTINCT id) num2 FROM user_game_log WHERE start_uid = #{id}) AS t2
     JOIN (SELECT COUNT(DISTINCT id) num3 FROM user_game_log WHERE rec_uid = #{id}) AS t3
```

**문제점**: 3개의 서브쿼리를 JOIN으로 연결하여 비효율적

**최적화 방안**:
```sql
SELECT 
    (SELECT COUNT(DISTINCT id) FROM out_game_ogl_bill WHERE user_id = #{id}) +
    (SELECT COUNT(DISTINCT id) FROM user_game_log WHERE start_uid = #{id}) +
    (SELECT COUNT(DISTINCT id) FROM user_game_log WHERE rec_uid = #{id}) AS total
```

또는 UNION ALL 사용:
```sql
SELECT COUNT(DISTINCT id) as total
FROM (
    SELECT id FROM out_game_ogl_bill WHERE user_id = #{id}
    UNION ALL
    SELECT id FROM user_game_log WHERE start_uid = #{id}
    UNION ALL
    SELECT id FROM user_game_log WHERE rec_uid = #{id}
) AS combined
```

**권장**: 첫 번째 방법 (서브쿼리 합산)이 더 간단하고 인덱스를 활용하기 쉬움

### 2.2 selectTwoTotalIncomeAndDayYH 쿼리

**현재 쿼리**:
```sql
SELECT IFNULL(SUM(a.rc_amount), 0) AS income,
    IFNULL(SUM(CASE WHEN a.gmt_create_ydmstr = CURDATE() THEN a.rc_amount ELSE 0 end), 0) as dayTotalIncome 
FROM sys_user_rebate_log a 
WHERE a.rc_id in (...)
```

**문제점**: CASE WHEN을 사용하여 두 번의 집계를 수행

**최적화 방안**: 별도 쿼리로 분리하거나, 인덱스를 활용하여 성능 향상
- 인덱스 `idx_rc_id_ydmstr`가 이미 추가되어 있으므로 성능 개선 예상

### 2.3 LIKE 쿼리 최적화

**현재 쿼리**:
```sql
WHERE t1.nickname like CONCAT('%',#{nickName},'%')
```

**문제점**: 
- 앞에 `%`가 있어 인덱스를 활용할 수 없음
- 전체 테이블 스캔 발생 가능

**최적화 방안**:
1. **전문 검색 인덱스 사용** (MySQL 5.6+):
   ```sql
   ALTER TABLE user ADD FULLTEXT INDEX idx_nickname_fulltext (nickname);
   ```
   ```sql
   WHERE MATCH(nickname) AGAINST(#{nickName} IN BOOLEAN MODE)
   ```

2. **검색어 길이 제한**: 최소 3자 이상만 검색 허용

3. **캐싱**: 자주 검색되는 키워드 결과 캐싱

**권장**: 전문 검색 인덱스 사용 (데이터가 많은 경우)

## 3. 인덱스 활용 최적화

### 3.1 복합 인덱스 순서

인덱스 컬럼 순서는 쿼리의 WHERE 조건 순서와 일치해야 합니다.

**예시**:
- 쿼리: `WHERE agency_id = ? AND is_delete = 0 AND status = 1`
- 인덱스: `idx_agency_delete_status (agency_id, is_delete, status)`

### 3.2 커버링 인덱스

SELECT 컬럼이 모두 인덱스에 포함되면 테이블 접근 없이 인덱스만으로 결과를 반환할 수 있습니다.

**예시**:
```sql
-- 인덱스: idx_rc_id_ydmstr (rc_id, gmt_create_ydmstr, rc_amount)
SELECT SUM(rc_amount) 
FROM sys_user_rebate_log 
WHERE rc_id = ? AND gmt_create_ydmstr = ?
```

## 4. 실행 계획 확인

### 4.1 EXPLAIN 사용

```sql
EXPLAIN SELECT ... FROM ... WHERE ...;
```

**확인 사항**:
- `type`: `ALL` (전체 스캔)은 피해야 함, `ref` 또는 `range` 이상 권장
- `key`: 사용된 인덱스 확인
- `rows`: 스캔되는 행 수 (작을수록 좋음)
- `Extra`: `Using filesort`, `Using temporary`는 성능 저하 요인

### 4.2 느린 쿼리 로그 활성화

MySQL 설정:
```sql
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 1; -- 1초 이상 쿼리 로깅
```

## 5. 권장 사항

1. **인덱스 추가**: `sql/optimization/add_indexes.sql` 실행
2. **쿼리 모니터링**: 느린 쿼리 로그 활성화 및 정기적 확인
3. **EXPLAIN 분석**: 새로운 쿼리 추가 시 반드시 실행 계획 확인
4. **캐싱 전략**: 자주 조회되는 데이터는 Redis 캐싱 고려
5. **페이지네이션**: 대량 데이터 조회 시 LIMIT 사용 필수

## 6. 참고

- [MySQL 인덱스 최적화 가이드](https://dev.mysql.com/doc/refman/8.0/en/optimization-indexes.html)
- [MyBatis 성능 최적화](https://mybatis.org/mybatis-3/ko/sqlmap-xml.html)

