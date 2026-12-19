USE hotel_operations;

INSERT INTO room_types (type_name, description, base_rate, max_occupancy) VALUES
  ('Standard King', 'King bed with workspace', 120.00, 2),
  ('Deluxe Twin', 'Two twin beds with city view', 155.00, 2),
  ('Family Suite', 'Two-room suite', 240.00, 4);

INSERT INTO rooms (room_number, floor, room_type_id, room_status, active) VALUES
  ('101', 1, 1, 'READY', TRUE),
  ('102', 1, 2, 'READY', TRUE),
  ('201', 2, 3, 'READY', TRUE);

INSERT INTO guests (guest_code, full_name, phone, email, address, identity_type, identity_reference) VALUES
  ('GST-001', 'Aarav Sharma', '+91 90000 00001', 'aarav@example.test', 'Mumbai', 'Passport', 'P-10001'),
  ('GST-002', 'Maya Iyer', '+91 90000 00002', 'maya@example.test', 'Bengaluru', 'National ID', 'ID-10002');

INSERT INTO reservations (reservation_number, guest_id, room_id, check_in_date, check_out_date, guest_count, booking_status, total_amount) VALUES
  ('RES-1001', 1, 1, '2027-01-10', '2027-01-13', 2, 'CONFIRMED', 360.00);
