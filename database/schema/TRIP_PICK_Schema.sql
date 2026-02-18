-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema trip_pick
-- -----------------------------------------------------
CREATE DATABASE IF NOT EXISTS `trip_pick` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci ;
CREATE SCHEMA IF NOT EXISTS `trip_pick` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci ;
USE `trip_pick` ;

-- -----------------------------------------------------
-- Table `trip_pick`.`sidos` (Preserved from TourAPI)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`sidos` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`sidos` (
  `no` INT NOT NULL AUTO_INCREMENT COMMENT '시도번호',
  `sido_code` INT NOT NULL COMMENT '시도코드',
  `sido_name` VARCHAR(20) NULL DEFAULT NULL COMMENT '시도이름',
  PRIMARY KEY (`no`),
  UNIQUE INDEX `sido_code_UNIQUE` (`sido_code` ASC) VISIBLE)
ENGINE = InnoDB
AUTO_INCREMENT = 18
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci
COMMENT = '시도정보테이블';


-- -----------------------------------------------------
-- Table `trip_pick`.`guguns` (Preserved from TourAPI)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`guguns` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`guguns` (
  `no` INT NOT NULL AUTO_INCREMENT COMMENT '구군번호',
  `sido_code` INT NOT NULL COMMENT '시도코드',
  `gugun_code` INT NOT NULL COMMENT '구군코드',
  `gugun_name` VARCHAR(20) NULL DEFAULT NULL COMMENT '구군이름',
  PRIMARY KEY (`no`),
  INDEX `guguns_sido_to_sidos_cdoe_fk_idx` (`sido_code` ASC) VISIBLE,
  INDEX `gugun_code_idx` (`gugun_code` ASC) VISIBLE,
  UNIQUE INDEX `uk_sido_gugun` (`sido_code` ASC, `gugun_code` ASC) VISIBLE,
  CONSTRAINT `guguns_sido_to_sidos_cdoe_fk`
    FOREIGN KEY (`sido_code`)
    REFERENCES `trip_pick`.`sidos` (`sido_code`))
ENGINE = InnoDB
AUTO_INCREMENT = 235
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci
COMMENT = '구군정보테이블';


-- -----------------------------------------------------
-- Table `trip_pick`.`contenttypes` (Preserved from TourAPI)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`content_types` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`content_types` (
  `content_type_id` INT NOT NULL COMMENT '콘텐츠타입번호',
  `content_type_name` VARCHAR(45) NULL DEFAULT NULL COMMENT '콘텐츠타입이름',
  PRIMARY KEY (`content_type_id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci
COMMENT = '콘텐츠타입정보테이블';


-- -----------------------------------------------------
-- Table `trip_pick`.`attractions` (Preserved from TourAPI)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`attractions` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`attractions` (
  `no` INT NOT NULL AUTO_INCREMENT COMMENT '명소코드',
  `content_id` INT NULL DEFAULT NULL COMMENT '콘텐츠번호',
  `title` VARCHAR(500) NULL DEFAULT NULL COMMENT '명소이름',
  `content_type_id` INT NULL DEFAULT NULL COMMENT '콘텐츠타입',
  `sido_code` INT NULL DEFAULT NULL COMMENT '시도코드',
  `gugun_code` INT NULL DEFAULT NULL COMMENT '구군코드',
  `first_image1` VARCHAR(100) NULL DEFAULT NULL COMMENT '이미지경로1',
  `first_image2` VARCHAR(100) NULL DEFAULT NULL COMMENT '이미지경로2',
  `map_level` INT NULL DEFAULT NULL COMMENT '줌레벨',
  `latitude` DECIMAL(20,17) NULL DEFAULT NULL COMMENT '위도',
  `longitude` DECIMAL(20,17) NULL DEFAULT NULL COMMENT '경도',
  `tel` VARCHAR(100) NULL DEFAULT NULL COMMENT '전화번호',
  `addr1` VARCHAR(100) NULL DEFAULT NULL COMMENT '주소1',
  `addr2` VARCHAR(100) NULL DEFAULT NULL COMMENT '주소2',
  `homepage` VARCHAR(1000) NULL DEFAULT NULL COMMENT '홈페이지',
  `overview` VARCHAR(10000) NULL DEFAULT NULL COMMENT '설명',
  PRIMARY KEY (`no`),
  UNIQUE KEY `uk_content_id` (`content_id`),
  INDEX `attractions_typeid_to_types_typeid_fk_idx` (`content_type_id` ASC) VISIBLE,
  INDEX `attractions_sido_to_sidos_code_fk_idx` (`sido_code` ASC) VISIBLE,
  INDEX `attractions_sigungu_to_guguns_gugun_fk_idx` (`gugun_code` ASC) VISIBLE,
  CONSTRAINT `attractions_area_to_sidos_code_fk`
    FOREIGN KEY (`sido_code`)
    REFERENCES `trip_pick`.`sidos` (`sido_code`),
  CONSTRAINT `attractions_sigungu_to_guguns_fk`
    FOREIGN KEY (`sido_code`, `gugun_code`)
    REFERENCES `trip_pick`.`guguns` (`sido_code`, `gugun_code`),
  CONSTRAINT `attractions_typeid_to_types_typeid_fk`
    FOREIGN KEY (`content_type_id`)
    REFERENCES `trip_pick`.`content_types` (`content_type_id`))
ENGINE = InnoDB
AUTO_INCREMENT = 56644
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci
COMMENT = '명소정보테이블';


-- -----------------------------------------------------
-- Table `trip_pick`.`users`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`users` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '아이디 (로그인용)',
    `nickname` VARCHAR(50) NOT NULL COMMENT '닉네임 (화면 표시용)',
    `email` VARCHAR(100) NOT NULL UNIQUE COMMENT '이메일',
    `password` VARCHAR(255) NOT NULL COMMENT '암호화된 비밀번호 (BCrypt)',
    `email_verified` BOOLEAN DEFAULT FALSE COMMENT '이메일 인증 여부',
    `profile_image` VARCHAR(500) COMMENT '프로필 이미지 URL',
    `status` ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') DEFAULT 'ACTIVE' COMMENT '계정 상태',
    `role` VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER' COMMENT '권한 (ROLE_USER, ROLE_ADMIN)',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `last_login_at` TIMESTAMP NULL COMMENT '마지막 로그인 시간',

    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='사용자 정보';


-- -----------------------------------------------------
-- Table `trip_pick`.`email_verifications`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`email_verifications` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`email_verifications` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NULL COMMENT '회원가입 후: user_id, 회원가입 전: NULL',
    `email` VARCHAR(100) NOT NULL COMMENT '인증할 이메일',
    `verification_code` CHAR(6) NOT NULL COMMENT '6자리 인증 코드',
    `expires_at` TIMESTAMP NOT NULL COMMENT '만료 시간 (발급 후 10분)',
    `verified_at` TIMESTAMP NULL COMMENT '인증 완료 시간',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    INDEX `idx_email` (`email`),
    INDEX `idx_code` (`verification_code`),
    INDEX `idx_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='이메일 인증 코드';


-- -----------------------------------------------------
-- Table `trip_pick`.`password_reset_tokens`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`password_reset_tokens` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`password_reset_tokens` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `token` VARCHAR(255) NOT NULL UNIQUE COMMENT 'UUID 또는 랜덤 토큰',
    `expires_at` TIMESTAMP NOT NULL COMMENT '만료 시간 (발급 후 1시간)',
    `used_at` TIMESTAMP NULL COMMENT '사용 완료 시간',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    INDEX `idx_token` (`token`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='비밀번호 재설정 토큰';


-- -----------------------------------------------------
-- Table `trip_pick`.`refresh_tokens`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`refresh_tokens` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`refresh_tokens` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `token` VARCHAR(500) NOT NULL UNIQUE COMMENT 'JWT Refresh Token',
    `expires_at` TIMESTAMP NOT NULL COMMENT '만료 시간 (발급 후 7일)',
    `revoked` BOOLEAN DEFAULT FALSE COMMENT '토큰 무효화 여부 (로그아웃 시)',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    INDEX `idx_token` (`token`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='JWT Refresh Token';


-- -----------------------------------------------------
-- Table `trip_pick`.`travel_plans`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`travel_plans` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`travel_plans` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '작성자 ID',
    `original_plan_id` BIGINT NULL COMMENT 'Fork된 원본 플랜 ID (NULL이면 Original)',
    `title` VARCHAR(200) NOT NULL COMMENT '여행 계획 제목',
    `description` TEXT NULL COMMENT '여행 설명',
    `thumbnail_url` VARCHAR(500) NULL COMMENT '썸네일 이미지 URL',
    `start_date` DATE NOT NULL COMMENT '여행 시작일',
    `end_date` DATE NOT NULL COMMENT '여행 종료일',
    `status` ENUM('PUBLIC', 'PRIVATE', 'SHARED') DEFAULT 'PUBLIC' COMMENT '공개 상태',
    `view_count` INT DEFAULT 0 COMMENT '조회수',
    `like_count` INT DEFAULT 0 COMMENT '좋아요 수',
    `fork_count` INT DEFAULT 0 COMMENT '스크랩/포크 수',
    `total_cost` BIGINT DEFAULT 0 COMMENT '총 예상 비용 (검색 필터용)',
    `tags` JSON NULL COMMENT '태그 목록 (JSON 배열)',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`original_plan_id`) REFERENCES `trip_pick`.`travel_plans`(`id`) ON DELETE SET NULL,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_original_plan_id` (`original_plan_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='여행 계획 (Fork 지원)';



-- -----------------------------------------------------
-- Table `trip_pick`.`plan_likes`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`plan_likes` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`plan_likes` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `plan_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (`plan_id`) REFERENCES `trip_pick`.`travel_plans`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_plan_user` (`plan_id`, `user_id`),
    INDEX `idx_plan_id` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='여행 계획 좋아요 (토글용)';


-- -----------------------------------------------------
-- Table `trip_pick`.`plan_members` (New for Collaboration)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`plan_members` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`plan_members` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `plan_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `role` ENUM('OWNER', 'EDITOR', 'VIEWER') DEFAULT 'VIEWER' COMMENT '멤버 권한',
    `status` ENUM('PENDING', 'ACCEPTED', 'REJECTED') DEFAULT 'PENDING' COMMENT '초대 수락 상태',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (`plan_id`) REFERENCES `trip_pick`.`travel_plans`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_plan_user` (`plan_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='여행 계획 협업 멤버';


-- -----------------------------------------------------
-- Table `trip_pick`.`plan_comments`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`plan_comments` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`plan_comments` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `plan_id` BIGINT NOT NULL COMMENT '여행 계획 ID',
    `user_id` BIGINT NOT NULL COMMENT '작성자 ID',
    `content` TEXT NOT NULL COMMENT '댓글 내용',
    `parent_id` BIGINT NULL COMMENT '대댓글인 경우 부모 댓글 ID',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`plan_id`) REFERENCES `trip_pick`.`travel_plans`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`parent_id`) REFERENCES `trip_pick`.`plan_comments`(`id`) ON DELETE CASCADE,
    INDEX `idx_plan_id` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='여행 계획 댓글';


-- -----------------------------------------------------
-- Table `trip_pick`.`plan_days` (New for Day Titles)
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`plan_days` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`plan_days` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `plan_id` BIGINT NOT NULL COMMENT '여행 계획 ID',
    `day_number` INT NOT NULL COMMENT '일차 (1, 2, 3...)',
    `date` DATE NOT NULL COMMENT '해당 일자 날짜',
    `title` VARCHAR(100) NULL COMMENT '사용자 지정 Day 제목',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (`plan_id`) REFERENCES `trip_pick`.`travel_plans`(`id`) ON DELETE CASCADE,
    UNIQUE KEY `uk_plan_day` (`plan_id`, `day_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='여행 계획 일자별 정보 (제목 등)';


-- -----------------------------------------------------
-- Table `trip_pick`.`plan_places`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`plan_places` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`plan_places` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `plan_id` BIGINT NOT NULL COMMENT '여행 계획 ID',
    `attraction_id` INT NOT NULL COMMENT '명소 ID',
    `day_number` INT NOT NULL COMMENT '여행 일차 (1, 2, 3...)',
    `order_index` INT NOT NULL COMMENT '해당 일차 내 순서 (0, 1, 2...)',
    `memo` VARCHAR(500) NULL COMMENT '장소 메모',
    `cost` INT DEFAULT 0 COMMENT '예상 비용 (원)',
    `tags` JSON NULL COMMENT '장소별 태그 목록 (JSON 배열)',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (`plan_id`) REFERENCES `trip_pick`.`travel_plans`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`attraction_id`) REFERENCES `trip_pick`.`attractions`(`no`) ON DELETE CASCADE,
    INDEX `idx_plan_id` (`plan_id`),
    INDEX `idx_attraction_id` (`attraction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='여행 계획 상세 장소 (블록)';


-- -----------------------------------------------------
-- Table `trip_pick`.`hot_places`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`hot_places` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`hot_places` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL COMMENT '장소명',
    `location` VARCHAR(200) NOT NULL COMMENT '위치',
    `latitude` DECIMAL(10, 7) NOT NULL COMMENT '위도',
    `longitude` DECIMAL(10, 7) NOT NULL COMMENT '경도',
    `count` INT DEFAULT 0 COMMENT '여행 계획 포함 횟수',
    `description` TEXT COMMENT '설명',
    `type` VARCHAR(50) COMMENT '장소 타입',
    `rating` DECIMAL(2, 1) COMMENT '평점',
    `rank_order` INT COMMENT '순위',
    `previous_rank` INT COMMENT '이전 순위',
    `change_rate` DECIMAL(5, 2) COMMENT '변동률(%)',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_rank` (`rank_order`),
    INDEX `idx_count` (`count` DESC),
    INDEX `idx_location` (`location`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='핫플레이스 정보';


-- -----------------------------------------------------
-- Table `trip_pick`.`hot_place_tags`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`hot_place_tags` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`hot_place_tags` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hot_place_id` BIGINT NOT NULL,
    `tag` VARCHAR(50) NOT NULL,
    FOREIGN KEY (`hot_place_id`) REFERENCES `trip_pick`.`hot_places`(`id`) ON DELETE CASCADE,
    INDEX `idx_hot_place_id` (`hot_place_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='핫플레이스 태그';


-- -----------------------------------------------------
-- Table `trip_pick`.`hot_place_travel_plans`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`hot_place_travel_plans` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`hot_place_travel_plans` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hot_place_id` BIGINT NOT NULL,
    `plan_name` VARCHAR(100) NOT NULL,
    FOREIGN KEY (`hot_place_id`) REFERENCES `trip_pick`.`hot_places`(`id`) ON DELETE CASCADE,
    INDEX `idx_hot_place_id` (`hot_place_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='핫플레이스 연관 여행 계획';


-- -----------------------------------------------------
-- Table `trip_pick`.`hot_place_stats`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`hot_place_stats` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`hot_place_stats` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `total_plans` INT DEFAULT 0 COMMENT '총 여행 계획 수',
    `total_places` INT DEFAULT 0 COMMENT '총 장소 수',
    `top_region` VARCHAR(100) COMMENT '인기 지역',
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='핫플레이스 통계';

-- 초기 데이터 삽입
INSERT INTO `trip_pick`.`hot_place_stats` (`total_plans`, `total_places`, `top_region`)
VALUES (0, 0, '제주특별자치도');


-- -----------------------------------------------------
-- Table `trip_pick`.`search_logs`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`search_logs` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`search_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NULL COMMENT '사용자 ID (로그인한 경우)',
    `search_type` VARCHAR(20) NOT NULL COMMENT 'KEYWORD 또는 TAG',
    `search_term` VARCHAR(100) NOT NULL COMMENT '검색어/태그명',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_search_term` (`search_term`),
    INDEX `idx_created_at` (`created_at`),
    INDEX `idx_search_type` (`search_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='검색 로그';


-- -----------------------------------------------------
-- Table `trip_pick`.`popular_tags`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`popular_tags` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`popular_tags` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `tag_name` VARCHAR(50) NOT NULL,
    `search_count` INT NOT NULL,
    `ranking` INT NOT NULL,
    `period` VARCHAR(20) NOT NULL COMMENT '7days, 30days, realtime',
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_tag_period` (`tag_name`, `period`),
    INDEX `idx_period_ranking` (`period`, `ranking`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='인기 태그 캐시';


-- -----------------------------------------------------
-- Table `trip_pick`.`notices`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`notices` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`notices` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL COMMENT '작성자 ID (관리자)',
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `category` VARCHAR(20) NOT NULL DEFAULT '안내' COMMENT '업데이트, 점검, 이벤트, 안내, 긴급',
    `is_pinned` BOOLEAN DEFAULT FALSE COMMENT '상단 고정 여부',
    `view_count` INT DEFAULT 0,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    INDEX `idx_category` (`category`),
    INDEX `idx_is_pinned` (`is_pinned`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='공지사항';


-- -----------------------------------------------------
-- Table `trip_pick`.`comment_likes`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`comment_likes` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`comment_likes` (
    `comment_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`comment_id`, `user_id`),
    FOREIGN KEY (`comment_id`) REFERENCES `trip_pick`.`plan_comments`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='댓글 좋아요';


-- -----------------------------------------------------
-- Table `trip_pick`.`notifications`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `trip_pick`.`notifications` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`notifications` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `receiver_id` BIGINT NOT NULL COMMENT '알림 받는 사람',
    `sender_id` BIGINT COMMENT '알림을 발생시킨 사람 (Optional)',
    `type` VARCHAR(50) NOT NULL COMMENT 'INVITE, COMMENT, REPLY, LIKE, KICK',
    `message` VARCHAR(255) NOT NULL,
    `related_url` VARCHAR(255) COMMENT '클릭 시 이동할 링크 (선택)',
    `related_id` BIGINT COMMENT '관련된 엔티티 ID (plan_id 등)',
    `is_read` BOOLEAN DEFAULT FALSE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`receiver_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`sender_id`) REFERENCES `trip_pick`.`users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='통합 알림';

DROP TABLE IF EXISTS `trip_pick`.`reports` ;

CREATE TABLE IF NOT EXISTS `trip_pick`.`reports` (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reporter_id BIGINT NOT NULL,
    reported_user_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL COMMENT 'PLAN, COMMENT',
    target_id BIGINT NOT NULL,
    reason_category VARCHAR(50) NOT NULL,
    reason_details TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_reports_reporter
        FOREIGN KEY (reporter_id)
        REFERENCES `trip_pick`.`users`(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reports_reported_user
        FOREIGN KEY (reported_user_id)
        REFERENCES `trip_pick`.`users`(id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
