CREATE DATABASE IF NOT EXISTS studentboo CHARACTER SET utf8mb4;
USE studentboo;

CREATE TABLE users (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  nama       VARCHAR(100) NOT NULL,
  email      VARCHAR(100) NOT NULL UNIQUE,
  password   VARCHAR(255) NOT NULL,                
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE courses (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  user_id          INT NOT NULL,
  nama             VARCHAR(100) NOT NULL,
  sks              TINYINT NOT NULL DEFAULT 3,
  jumlah_pertemuan TINYINT NOT NULL DEFAULT 14,
  target_nisbi     VARCHAR(2) NOT NULL DEFAULT 'A',
  batas_lemah      TINYINT UNSIGNED NOT NULL DEFAULT 55,  
  batas_aman       TINYINT UNSIGNED NOT NULL DEFAULT 75,  
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);


CREATE TABLE grade_groups (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  course_id INT NOT NULL,
  nama      VARCHAR(50) NOT NULL,                  
  bobot     TINYINT UNSIGNED NOT NULL,             
  FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

CREATE TABLE components (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  course_id   INT NOT NULL,                        
  group_id    INT NOT NULL,
  nama        VARCHAR(50) NOT NULL,                
  tipe        ENUM('tugas','quiz','ujian','project','lainnya') NOT NULL DEFAULT 'tugas',
  bobot       TINYINT UNSIGNED NOT NULL,           
  jumlah_item TINYINT UNSIGNED NOT NULL DEFAULT 1,
  FOREIGN KEY (course_id) REFERENCES courses(id)      ON DELETE CASCADE,
  FOREIGN KEY (group_id)  REFERENCES grade_groups(id) ON DELETE CASCADE
);

CREATE TABLE items (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  course_id    INT NOT NULL,
  component_id INT NOT NULL,
  judul        VARCHAR(100) NOT NULL,              
  urutan       TINYINT UNSIGNED NOT NULL DEFAULT 1,
  nilai        DECIMAL(5,2) NULL,                  
  deadline     DATETIME NULL,                      
  materi       VARCHAR(150) NULL,                  
  link         VARCHAR(255) NULL,
  selesai      TINYINT(1) NOT NULL DEFAULT 0,      
  FOREIGN KEY (course_id)    REFERENCES courses(id)    ON DELETE CASCADE,
  FOREIGN KEY (component_id) REFERENCES components(id) ON DELETE CASCADE
);

CREATE TABLE schedules (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  user_id     INT NOT NULL,
  course_id   INT NOT NULL,
  hari        TINYINT NOT NULL,                    
  jam_mulai   TIME NOT NULL,
  jam_selesai TIME NOT NULL,
  ruang       VARCHAR(50) NULL,
  link        VARCHAR(255) NULL,                   
  FOREIGN KEY (user_id)   REFERENCES users(id)   ON DELETE CASCADE,
  FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);
