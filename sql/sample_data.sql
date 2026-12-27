-- Optional demo rows (all names and details are made up)
USE student_db;

INSERT INTO students (roll_no, name, email, course, semester, phone) VALUES
  ('BCA001', 'Aarav Sharma', 'aarav.sharma@example.com', 'BCA', 4, '9000000001'),
  ('BCA002', 'Diya Verma',   'diya.verma@example.com',   'BCA', 4, '9000000002'),
  ('BCA003', 'Rohan Das',    'rohan.das@example.com',    'BCA', 2, NULL),
  ('BBA001', 'Meera Singh',  'meera.singh@example.com',  'BBA', 3, '9000000004'),
  ('BSC001', 'Kabir Khan',   'kabir.khan@example.com',   'BSc', 5, '9000000005');
