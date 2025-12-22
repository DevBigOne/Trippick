-- 여행 계획 1000개 생성 및 상세 데이터(일정, 장소) 추가
-- user_id: 1~300 (data-users.sql 연동)
-- attraction_id: DB에 존재하는 attractions 테이블의 no를 참조

-- 1. 기존 데이터 삭제 (순서 중요: 자식 테이블 -> 부모 테이블)
DELETE FROM plan_places;
DELETE FROM plan_days;
DELETE FROM travel_plans;

-- 2. Travel Plans 생성 (ID 1 ~ 1000 명시적 삽입)
INSERT INTO travel_plans (id, user_id, title, description, thumbnail_url, start_date, end_date, total_cost, tags, view_count, like_count, fork_count, status, created_at, updated_at)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 1000
)
SELECT 
    n, -- id 명시
    FLOOR(1 + RAND() * 300), -- user_id
    CONCAT(
        CASE FLOOR(RAND() * 4) 
            WHEN 0 THEN '[봄] ' WHEN 1 THEN '[여름] ' WHEN 2 THEN '[가을] ' ELSE '[겨울] ' 
        END, 
        CASE FLOOR(RAND() * 5)
            WHEN 0 THEN '제주도 ' WHEN 1 THEN '부산 ' WHEN 2 THEN '강릉 ' WHEN 3 THEN '서울 ' ELSE '전국 '
        END,
        CASE FLOOR(RAND() * 5)
            WHEN 0 THEN '힐링 여행' WHEN 1 THEN '맛집 탐방' WHEN 2 THEN '액티비티' WHEN 3 THEN '호캉스' ELSE '가족 여행'
        END,
        ' ', n
    ),
    CONCAT('여행 계획 설명입니다. 번호: ', n),
    CONCAT('/images/dummy/', FLOOR(1 + RAND() * 15), '.jpg'), -- 로컬 이미지 사용
    '2024-01-01',
    '2024-01-03', -- 2박 3일 가정
    FLOOR(10 + RAND() * 90) * 10000,
    -- 태그 생성 (tags.ts 기반 랜덤 조합)
    CAST(CONCAT('["', 
        CASE FLOOR(RAND() * 5)
            WHEN 0 THEN '제주' WHEN 1 THEN '부산' WHEN 2 THEN '강릉' WHEN 3 THEN '서울' ELSE '여수'
        END, 
        '","',
        CASE FLOOR(RAND() * 5)
            WHEN 0 THEN '힐링' WHEN 1 THEN '맛집투어' WHEN 2 THEN '액티비티' WHEN 3 THEN '호캉스' ELSE '가족여행'
        END,
        '","',
        CASE FLOOR(RAND() * 4)
            WHEN 0 THEN '봄' WHEN 1 THEN '여름' WHEN 2 THEN '가을' ELSE '겨울'
        END,
        '"]') AS JSON),
    FLOOR(RAND() * 1001),
    FLOOR(RAND() * 201),
    FLOOR(RAND() * 51),
    'PUBLIC',
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 365) DAY),
    NOW()
FROM seq;

-- 3. Plan Days 생성 (각 플랜당 3일차 생성)
INSERT INTO plan_days (plan_id, day_number, date, title)
SELECT 
    tp.id,
    d.day_num,
    DATE_ADD(tp.start_date, INTERVAL (d.day_num - 1) DAY),
    CONCAT(d.day_num, '일차 일정')
FROM travel_plans tp
CROSS JOIN (
    SELECT 1 AS day_num UNION ALL SELECT 2 UNION ALL SELECT 3
) d;

-- 4. Plan Places 생성 (각 Day당 3개 장소 랜덤 배치)
-- MySQL 8.0 호환: ROW_NUMBER()를 사용하여 랜덤하게 attraction을 매핑 (OFFSET 오류 해결)
INSERT INTO plan_places (plan_id, attraction_id, day_number, order_index, memo, cost, tags)
SELECT 
    pd.plan_id,
    attr.no,
    pd.day_number,
    idx.seq,
    CONCAT(
        CASE FLOOR(RAND() * 5)
            WHEN 0 THEN '여기 진짜 좋아요! ' WHEN 1 THEN '꼭 가봐야 할 곳. ' WHEN 2 THEN '사진 맛집. ' WHEN 3 THEN '사람 많음 주의. ' ELSE '강추! '
        END,
        '메모 ', idx.seq
    ),
    FLOOR(1 + RAND() * 50) * 1000, -- 예상 비용 1000 ~ 50000
    CAST('[]' AS JSON)
FROM plan_days pd
CROSS JOIN (
    SELECT 0 AS seq UNION ALL SELECT 1 UNION ALL SELECT 2
) idx
JOIN (
    -- Attraction 테이블에서 랜덤하게 10,000개만 뽑아서 순번 매김 (ROW_NUMBER 사용)
    -- 이를 통해 존재하지 않는 ID 참조 오류 방지 및 랜덤성 확보
    SELECT no, ROW_NUMBER() OVER (ORDER BY RAND()) as rn 
    FROM attractions 
    LIMIT 10000
) attr ON attr.rn = ((pd.plan_id * 10 + pd.day_number * 3 + idx.seq) % 10000) + 1
WHERE pd.plan_id <= 1000;
