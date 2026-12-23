# ROW_NUMBER()로 그룹별 최신 1건 뽑기

여러 행 중에서 "각 그룹별로 가장 최근 1건만" 뽑을 때 쓰는 패턴입니다.
Oracle 기준으로 작성했습니다.

## 상황
사원별로 여러 번의 발령 이력이 쌓여 있을 때, **사원마다 가장 최근 발령 1건만** 보고 싶다.

## 예제 데이터
```sql
CREATE TABLE EMP_HISTORY (
    EMP_ID    NUMBER
  , CHANGE_DT DATE
  , POSITION  VARCHAR2(30 CHAR)
);

INSERT INTO EMP_HISTORY VALUES (1, DATE '2024-01-01', '사원');
INSERT INTO EMP_HISTORY VALUES (1, DATE '2025-03-01', '대리');
INSERT INTO EMP_HISTORY VALUES (1, DATE '2026-06-01', '과장');
INSERT INTO EMP_HISTORY VALUES (2, DATE '2024-05-01', '사원');
INSERT INTO EMP_HISTORY VALUES (2, DATE '2026-02-01', '대리');
```

## 핵심 쿼리
```sql
SELECT EMP_ID, CHANGE_DT, POSITION
  FROM (
        SELECT A.EMP_ID
             , A.CHANGE_DT
             , A.POSITION
             , ROW_NUMBER() OVER (
                   PARTITION BY A.EMP_ID        -- 사원별로 그룹을 나누고
                   ORDER BY A.CHANGE_DT DESC    -- 최근 날짜가 1번이 되도록 번호 매김
               ) AS RN
          FROM EMP_HISTORY A
       )
 WHERE RN = 1;                                  -- 각 그룹의 1번만 남김
```

### 결과
| EMP_ID | CHANGE_DT | POSITION |
|---|---|---|
| 1 | 2026-06-01 | 과장 |
| 2 | 2026-02-01 | 대리 |

## 배운 점
- `PARTITION BY`는 "어떤 단위로 그룹을 나눌지", `ORDER BY`는 "그 안에서 몇 번을 1번으로 둘지"를 정한다.
- 바깥에서 `RN = 1`로 걸러야 그룹별 1건이 나온다. 안쪽 인라인 뷰에서는 못 거른다(아직 번호가 매겨지는 중이라).

## RANK() · DENSE_RANK() 와 차이
- `ROW_NUMBER()` — 동점이어도 무조건 1, 2, 3 (한 건만 필요할 때)
- `RANK()` — 동점이면 1, 1, 3 (공동 순위, 다음 번호 건너뜀)
- `DENSE_RANK()` — 동점이면 1, 1, 2 (공동 순위, 다음 번호 안 건너뜀)

날짜가 같은 발령이 2건 있을 수 있다면, `ORDER BY`에 기준을 하나 더 넣어(예: 등록 시각) 1건으로 확정하는 게 안전하다.
