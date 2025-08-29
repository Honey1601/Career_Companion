-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS smart_companion;
USE smart_companion;

-- Drop triggers first (if they exist)
DROP TRIGGER IF EXISTS after_task_completed;
DROP TRIGGER IF EXISTS after_goal_completed;
DROP TRIGGER IF EXISTS after_resume_created;

-- Drop tables in reverse order of dependency
DROP TABLE IF EXISTS goal_achievement_logs;
DROP TABLE IF EXISTS goal_tasks;
DROP TABLE IF EXISTS logs;
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS goals;
DROP TABLE IF EXISTS resumes;

-- Create tasks table
CREATE TABLE IF NOT EXISTS tasks (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(500) NOT NULL,
  status ENUM('PENDING', 'DONE') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  completed_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- Create goals table
CREATE TABLE IF NOT EXISTS goals (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(500) NOT NULL,
  status ENUM('PENDING', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  completed_at TIMESTAMP NULL DEFAULT NULL
) ENGINE=InnoDB;

-- Create goal_tasks junction table
CREATE TABLE IF NOT EXISTS goal_tasks (
  goal_id INT NOT NULL,
  task_id INT NOT NULL,
  PRIMARY KEY (goal_id, task_id),
  FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE,
  FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Create resumes table
CREATE TABLE IF NOT EXISTS resumes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  content TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Create logs table
CREATE TABLE IF NOT EXISTS logs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  message VARCHAR(1000) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Create goal_achievement_logs table
CREATE TABLE IF NOT EXISTS goal_achievement_logs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  goal_id INT NOT NULL,
  message VARCHAR(1000) NOT NULL,
  achieved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Trigger to handle task completion
DELIMITER //
CREATE TRIGGER after_task_completed 
BEFORE UPDATE ON tasks 
FOR EACH ROW 
BEGIN 
  IF NEW.status = 'DONE' AND (OLD.status IS NULL OR OLD.status != 'DONE') THEN 
    SET NEW.completed_at = CURRENT_TIMESTAMP;
    INSERT INTO logs (message) VALUES (CONCAT('Task completed: ', NEW.name));
  END IF; 
END//
DELIMITER ;

-- Trigger to handle goal completion
DELIMITER //
CREATE TRIGGER after_goal_completed 
BEFORE UPDATE ON goals 
FOR EACH ROW 
BEGIN 
  IF NEW.status = 'COMPLETED' AND (OLD.status IS NULL OR OLD.status != 'COMPLETED') THEN 
    SET NEW.completed_at = CURRENT_TIMESTAMP;
    INSERT INTO logs (message) VALUES (CONCAT('Goal completed: ', NEW.name));
    INSERT INTO goal_achievement_logs (goal_id, message) 
    VALUES (NEW.id, 'Goal marked as completed');
  END IF; 
END//
DELIMITER ;

-- Trigger to log new resume creation
DELIMITER //
CREATE TRIGGER after_resume_created 
AFTER INSERT ON resumes 
FOR EACH ROW 
BEGIN 
  INSERT INTO logs (message) VALUES (CONCAT('New resume saved (ID: ', NEW.id, ')'));
END//
DELIMITER ;

-- Insert sample data (optional)
-- INSERT INTO tasks (name) VALUES ('Complete project setup'), ('Write documentation');
-- INSERT INTO goals (name) VALUES ('Become proficient in Java'), ('Learn Spring Boot');
-- INSERT INTO resumes (content) VALUES ('Sample resume content');