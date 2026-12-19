CREATE DATABASE IF NOT EXISTS hotel_operations CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hotel_operations;

CREATE TABLE room_types (
  id BIGINT NOT NULL AUTO_INCREMENT,
  type_name VARCHAR(80) NOT NULL,
  description VARCHAR(500),
  base_rate DECIMAL(12,2) NOT NULL,
  max_occupancy INT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_room_type_name UNIQUE (type_name),
  CONSTRAINT chk_room_type_rate CHECK (base_rate > 0),
  CONSTRAINT chk_room_type_occupancy CHECK (max_occupancy > 0)
) ENGINE=InnoDB;

CREATE TABLE rooms (
  id BIGINT NOT NULL AUTO_INCREMENT,
  room_number VARCHAR(20) NOT NULL,
  floor INT NOT NULL,
  room_type_id BIGINT NOT NULL,
  room_status VARCHAR(30) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  CONSTRAINT uk_room_number UNIQUE (room_number),
  CONSTRAINT fk_room_type FOREIGN KEY (room_type_id) REFERENCES room_types(id),
  INDEX ix_rooms_room_type (room_type_id)
) ENGINE=InnoDB;

CREATE TABLE guests (
  id BIGINT NOT NULL AUTO_INCREMENT,
  guest_code VARCHAR(30) NOT NULL,
  full_name VARCHAR(120) NOT NULL,
  phone VARCHAR(30),
  email VARCHAR(120),
  address VARCHAR(300),
  identity_type VARCHAR(50) NOT NULL,
  identity_reference VARCHAR(80) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_guest_code UNIQUE (guest_code),
  CONSTRAINT uk_guest_identity UNIQUE (identity_type, identity_reference)
) ENGINE=InnoDB;

CREATE TABLE reservations (
  id BIGINT NOT NULL AUTO_INCREMENT,
  reservation_number VARCHAR(30) NOT NULL,
  guest_id BIGINT NOT NULL,
  room_id BIGINT NOT NULL,
  check_in_date DATE NOT NULL,
  check_out_date DATE NOT NULL,
  guest_count INT NOT NULL,
  booking_status VARCHAR(30) NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_reservation_number UNIQUE (reservation_number),
  CONSTRAINT fk_reservation_guest FOREIGN KEY (guest_id) REFERENCES guests(id),
  CONSTRAINT fk_reservation_room FOREIGN KEY (room_id) REFERENCES rooms(id),
  CONSTRAINT chk_reservation_dates CHECK (check_out_date > check_in_date),
  CONSTRAINT chk_reservation_guests CHECK (guest_count > 0),
  CONSTRAINT chk_reservation_amount CHECK (total_amount >= 0),
  INDEX ix_reservations_room_dates (room_id, check_in_date, check_out_date),
  INDEX ix_reservations_guest (guest_id)
) ENGINE=InnoDB;

CREATE TABLE housekeeping_tasks (
  id BIGINT NOT NULL AUTO_INCREMENT,
  room_id BIGINT NOT NULL,
  reservation_id BIGINT NULL,
  task_date DATE NOT NULL,
  task_type VARCHAR(30) NOT NULL,
  assigned_to VARCHAR(100),
  task_status VARCHAR(30) NOT NULL,
  remarks VARCHAR(500),
  PRIMARY KEY (id),
  CONSTRAINT fk_task_room FOREIGN KEY (room_id) REFERENCES rooms(id),
  CONSTRAINT fk_task_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
  INDEX ix_tasks_room_status (room_id, task_status),
  INDEX ix_tasks_reservation (reservation_id)
) ENGINE=InnoDB;
