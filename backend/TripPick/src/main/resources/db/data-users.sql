-- 사용자 300명 생성 (ID 1 ~ 300)
-- 비밀번호는 모두 '123qwe!@#' (BCrypt 암호화된 값: $2a$10$7xJx2fqRrCglzt0zG51vxeUb6mwGXmMyBxryQ4QW8oaOm3mW3rbZ6)

-- 기존 데이터 삭제 (ON DELETE CASCADE로 인해 연관된 travel_plans 등도 함께 삭제됨)
DELETE FROM users;

-- AUTO_INCREMENT 초기화 (선택적: ID를 1부터 다시 시작하고 싶을 때 필요하지만, 아래 INSERT에서 명시적 ID를 사용하므로 필수는 아니지만 안전을 위해)
-- ALTER TABLE users AUTO_INCREMENT = 1;

INSERT IGNORE INTO users (id, username, email, password, nickname, profile_image, role, created_at, updated_at)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 300
)
SELECT n,
       CONCAT('user', n), -- username 추가
       CONCAT('user', n, '@example.com'), 
       '$2a$10$7xJx2fqRrCglzt0zG51vxeUb6mwGXmMyBxryQ4QW8oaOm3mW3rbZ6', 
       CASE WHEN n = 1 THEN 'ADMIN1' ELSE
       CONCAT(
           CASE (n % 10) 
               WHEN 0 THEN '행복한' WHEN 1 THEN '졸린' WHEN 2 THEN '배고픈' WHEN 3 THEN '신난' WHEN 4 THEN '우울한' 
               WHEN 5 THEN '용감한' WHEN 6 THEN '소심한' WHEN 7 THEN '시크한' WHEN 8 THEN '귀여운' ELSE '친절한' 
           END,
           CASE (n % 5)
               WHEN 0 THEN '여행자' WHEN 1 THEN '개발자' WHEN 2 THEN '다람쥐' WHEN 3 THEN '호랑이' ELSE '고양이'
           END, 
           n
       ) END,
       CONCAT('https://api.dicebear.com/7.x/avataaars/svg?seed=user', n), 
       CASE WHEN n = 1 THEN 'ROLE_ADMIN' ELSE 'ROLE_USER' END,
       NOW(), 
       NOW() 
FROM seq;

-- -----------------------------------------------------
-- 신고 더미 데이터 (reports)
-- -----------------------------------------------------
INSERT IGNORE INTO reports (reporter_id, reported_user_id, target_type, target_id, reason_category, reason_details) VALUES
(1, 2, 'PLAN', 10, '욕설 및 비하 발언', '계획 설명에 부적절한 언어가 포함되어 있습니다.'),
(3, 2, 'COMMENT', 101, '부적절한 홍보/스팸', '댓글로 자신의 유튜브 채널을 홍보하고 있습니다.'),
(4, 2, 'PLAN', 10, '욕설 및 비하 발언', '공격적인 말투로 계획을 작성했습니다.'),
(1, 5, 'COMMENT', 105, '음란성/불건전한 내용', '부적절한 단어를 사용한 댓글입니다.'),
(2, 5, 'COMMENT', 105, '음란성/불건전한 내용', '내용이 매우 불건전합니다.'),
(5, 1, 'PLAN', 5, '기타 사유', '잘못된 정보를 전달하고 있는 것 같습니다.');
