CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(40) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  nickname VARCHAR(60) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  study_stage VARCHAR(40), daily_available_minutes INT NOT NULL DEFAULT 120,
  avatar_url VARCHAR(255), last_login_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  version INT NOT NULL DEFAULT 0,
  CONSTRAINT ck_user_minutes CHECK (daily_available_minutes BETWEEN 10 AND 1440)
);

CREATE TABLE subject (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL, category VARCHAR(50), target_level INT NOT NULL DEFAULT 5,
  current_level INT NOT NULL DEFAULT 3, weakness_level INT NOT NULL DEFAULT 3,
  color_tag VARCHAR(20) DEFAULT '#409EFF', sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_subject_user_name(user_id,name), KEY idx_subject_user(user_id),
  CONSTRAINT fk_subject_user FOREIGN KEY(user_id) REFERENCES sys_user(id),
  CONSTRAINT ck_subject_level CHECK (target_level BETWEEN 1 AND 5 AND current_level BETWEEN 1 AND 5 AND weakness_level BETWEEN 1 AND 5)
);

CREATE TABLE learning_goal (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL,
  title VARCHAR(120) NOT NULL, description VARCHAR(1000), goal_type VARCHAR(40) NOT NULL,
  target_date DATE NOT NULL, daily_minutes INT NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  progress DECIMAL(5,2) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  version INT NOT NULL DEFAULT 0, KEY idx_goal_user_status(user_id,status), KEY idx_goal_target(target_date),
  CONSTRAINT fk_goal_user FOREIGN KEY(user_id) REFERENCES sys_user(id),
  CONSTRAINT ck_goal_progress CHECK(progress BETWEEN 0 AND 100)
);

CREATE TABLE goal_subject (
  goal_id BIGINT NOT NULL, subject_id BIGINT NOT NULL, weight DECIMAL(5,2) NOT NULL DEFAULT 1,
  PRIMARY KEY(goal_id,subject_id),
  CONSTRAINT fk_gs_goal FOREIGN KEY(goal_id) REFERENCES learning_goal(id) ON DELETE CASCADE,
  CONSTRAINT fk_gs_subject FOREIGN KEY(subject_id) REFERENCES subject(id)
);

CREATE TABLE learning_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, goal_id BIGINT NOT NULL,
  name VARCHAR(140) NOT NULL, plan_type VARCHAR(40) NOT NULL, start_date DATE NOT NULL, end_date DATE NOT NULL,
  total_days INT NOT NULL, daily_minutes INT NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  generation_source VARCHAR(30) NOT NULL DEFAULT 'RULE_ENGINE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_plan_user(user_id), KEY idx_plan_goal(goal_id),
  CONSTRAINT fk_plan_user FOREIGN KEY(user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_plan_goal FOREIGN KEY(goal_id) REFERENCES learning_goal(id)
);

CREATE TABLE plan_stage (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, plan_id BIGINT NOT NULL, name VARCHAR(80) NOT NULL,
  description VARCHAR(500), stage_order INT NOT NULL, start_date DATE NOT NULL, end_date DATE NOT NULL,
  target_percentage DECIMAL(5,2) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_stage_order(plan_id,stage_order),
  CONSTRAINT fk_stage_plan FOREIGN KEY(plan_id) REFERENCES learning_plan(id) ON DELETE CASCADE
);

CREATE TABLE study_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, goal_id BIGINT, plan_id BIGINT,
  stage_id BIGINT, subject_id BIGINT, title VARCHAR(160) NOT NULL, description VARCHAR(1000),
  task_type VARCHAR(20) NOT NULL, priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', status VARCHAR(20) NOT NULL DEFAULT 'TODO',
  planned_date DATE NOT NULL, deadline DATETIME, estimated_minutes INT NOT NULL, actual_minutes INT NOT NULL DEFAULT 0,
  completion_quality INT, accuracy_rate DECIMAL(5,2), difficulty_score INT, completion_note VARCHAR(1000), completed_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  version INT NOT NULL DEFAULT 0,
  KEY idx_task_user_date(user_id,planned_date), KEY idx_task_user_status(user_id,status), KEY idx_task_subject(subject_id), KEY idx_task_deadline(deadline),
  CONSTRAINT fk_task_user FOREIGN KEY(user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_task_goal FOREIGN KEY(goal_id) REFERENCES learning_goal(id),
  CONSTRAINT fk_task_plan FOREIGN KEY(plan_id) REFERENCES learning_plan(id),
  CONSTRAINT fk_task_stage FOREIGN KEY(stage_id) REFERENCES plan_stage(id),
  CONSTRAINT fk_task_subject FOREIGN KEY(subject_id) REFERENCES subject(id),
  CONSTRAINT ck_task_minutes CHECK(estimated_minutes > 0 AND actual_minutes >= 0)
);

CREATE TABLE study_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, task_id BIGINT, subject_id BIGINT NOT NULL,
  study_date DATE NOT NULL, start_time TIME, end_time TIME, duration_minutes INT NOT NULL,
  accuracy_rate DECIMAL(5,2), concentration_score INT, difficulty_score INT, note VARCHAR(1000),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_record_user_date(user_id,study_date), KEY idx_record_subject(subject_id),
  CONSTRAINT fk_record_user FOREIGN KEY(user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_record_task FOREIGN KEY(task_id) REFERENCES study_task(id),
  CONSTRAINT fk_record_subject FOREIGN KEY(subject_id) REFERENCES subject(id),
  CONSTRAINT ck_record_duration CHECK(duration_minutes BETWEEN 1 AND 720)
);

CREATE TABLE recommendation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, goal_id BIGINT,
  strategy_code VARCHAR(60) NOT NULL, recommendation_type VARCHAR(40) NOT NULL,
  title VARCHAR(160) NOT NULL, content VARCHAR(1000) NOT NULL, reason VARCHAR(1000) NOT NULL,
  priority VARCHAR(20) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'UNREAD',
  generated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, read_at DATETIME, accepted_at DATETIME, expires_at DATETIME,
  KEY idx_rec_user_status(user_id,status), KEY idx_rec_expires(expires_at),
  CONSTRAINT fk_rec_user FOREIGN KEY(user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_rec_goal FOREIGN KEY(goal_id) REFERENCES learning_goal(id)
);

CREATE TABLE notification (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, type VARCHAR(40) NOT NULL,
  title VARCHAR(160) NOT NULL, content VARCHAR(1000) NOT NULL, related_type VARCHAR(40), related_id BIGINT,
  status VARCHAR(20) NOT NULL DEFAULT 'UNREAD', created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, read_at DATETIME,
  KEY idx_notification_user_status(user_id,status),
  CONSTRAINT fk_notification_user FOREIGN KEY(user_id) REFERENCES sys_user(id)
);

CREATE TABLE system_config (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, config_key VARCHAR(100) NOT NULL UNIQUE,
  config_value VARCHAR(500) NOT NULL, value_type VARCHAR(20) NOT NULL,
  description VARCHAR(500), enabled BOOLEAN NOT NULL DEFAULT TRUE,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

