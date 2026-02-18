-- -----------------------------------------------------
-- Schema trip_pick
-- -----------------------------------------------------
CREATE DATABASE IF NOT EXISTS `trip_pick` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci ;
USE `trip_pick` ;

-- -----------------------------------------------------
-- Table `users`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `nickname` VARCHAR(50) NOT NULL,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `email_verified` TINYINT(1) DEFAULT 0,
  `profile_image` VARCHAR(255) NULL,
  `status` VARCHAR(20) DEFAULT 'ACTIVE' COMMENT 'ACTIVE, SUSPENDED, DORMANT',
  `role` VARCHAR(20) DEFAULT 'ROLE_USER' COMMENT 'ROLE_USER, ROLE_ADMIN',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `last_login_at` TIMESTAMP NULL,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `username_UNIQUE` (`username` ASC) VISIBLE,
  UNIQUE INDEX `email_UNIQUE` (`email` ASC) VISIBLE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `email_verifications`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `email_verifications` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(100) NOT NULL,
  `verification_code` VARCHAR(10) NOT NULL,
  `expires_at` TIMESTAMP NOT NULL,
  `verified_at` TIMESTAMP NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_email` (`email` ASC)
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `travel_plans`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `travel_plans` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `original_plan_id` BIGINT NULL,
  `title` VARCHAR(100) NOT NULL,
  `description` TEXT NULL,
  `thumbnail_url` VARCHAR(255) NULL,
  `start_date` DATE NULL,
  `endDate` DATE NULL,
  `total_cost` INT DEFAULT 0,
  `tags` JSON NULL,
  `status` VARCHAR(20) DEFAULT 'PUBLIC' COMMENT 'PUBLIC, PRIVATE',
  `view_count` INT DEFAULT 0,
  `like_count` INT DEFAULT 0,
  `fork_count` INT DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_travel_plans_user`
    FOREIGN KEY (`user_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `plan_members`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `plan_members` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `role` VARCHAR(20) DEFAULT 'EDITOR' COMMENT 'OWNER, EDITOR, VIEWER',
  `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING, ACCEPTED, REJECTED',
  `joined_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `idx_plan_user_unique` (`plan_id`, `user_id`),
  CONSTRAINT `fk_plan_members_plan`
    FOREIGN KEY (`plan_id`)
    REFERENCES `travel_plans` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_plan_members_user`
    FOREIGN KEY (`user_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `plan_days`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `plan_days` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_id` BIGINT NOT NULL,
  `day_number` INT NOT NULL,
  `date` DATE NULL,
  `title` VARCHAR(100) NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_plan_days_plan`
    FOREIGN KEY (`plan_id`)
    REFERENCES `travel_plans` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `plan_places`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `plan_places` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_id` BIGINT NOT NULL,
  `day_number` INT NOT NULL,
  `attraction_id` INT NOT NULL,
  `order_index` INT NOT NULL,
  `memo` TEXT NULL,
  `cost` INT DEFAULT 0,
  `tags` JSON NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_plan_places_plan`
    FOREIGN KEY (`plan_id`)
    REFERENCES `travel_plans` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `plan_comments`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `plan_comments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `parent_id` BIGINT NULL,
  `content` TEXT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_atMap` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_plan_comments_plan`
    FOREIGN KEY (`plan_id`)
    REFERENCES `travel_plans` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_plan_comments_user`
    FOREIGN KEY (`user_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_plan_comments_parent`
    FOREIGN KEY (`parent_id`)
    REFERENCES `plan_comments` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `plan_likes`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `plan_likes` (
  `plan_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`plan_id`, `user_id`),
  CONSTRAINT `fk_plan_likes_plan`
    FOREIGN KEY (`plan_id`)
    REFERENCES `travel_plans` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_plan_likes_user`
    FOREIGN KEY (`user_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `notifications` 
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `notifications` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `receiver_id` BIGINT NOT NULL,
  `sender_id` BIGINT NOT NULL,
  `type` VARCHAR(50) NOT NULL COMMENT 'COMMENT, REPLY, LIKE, INVITE, INVITATION_ACCEPT, INVITATION_REJECT, KICK, etc',
  `message` VARCHAR(255) NOT NULL,
  `related_url` VARCHAR(255) NULL,
  `related_id` BIGINT NULL,
  `is_read` TINYINT(1) DEFAULT 0,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `fk_notifications_receiver_idx` (`receiver_id` ASC) VISIBLE,
  CONSTRAINT `fk_notifications_receiver`
    FOREIGN KEY (`receiver_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `reports` (정상 추가)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `reports` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `reporter_id` BIGINT NOT NULL,
  `reported_user_id` BIGINT NOT NULL,
  `target_type` VARCHAR(20) NOT NULL COMMENT 'PLAN, COMMENT',
  `target_id` BIGINT NOT NULL,
  `reason_category` VARCHAR(50) NOT NULL,
  `reason_details` TEXT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `fk_reports_reporter_idx` (`reporter_id` ASC) VISIBLE,
  INDEX `fk_reports_reported_user_idx` (`reported_user_id` ASC) VISIBLE,
  CONSTRAINT `fk_reports_reporter`
    FOREIGN KEY (`reporter_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE,
  CONSTRAINT `fk_reports_reported_user`
    FOREIGN KEY (`reported_user_id`)
    REFERENCES `users` (`id`)
    ON DELETE CASCADE
) ENGINE = InnoDB;
