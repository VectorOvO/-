-- Ensure that the documented course-demo credentials work immediately after Flyway initialization.
-- demo  / Demo@123456
-- admin / Admin@123456
UPDATE sys_user
SET password_hash = '$2a$10$yO5wz8d20X/SomvpiypGfO4O0bS6grVyiQyyb5UDU/puACwbSZGwC'
WHERE username = 'demo';

UPDATE sys_user
SET password_hash = '$2a$10$3iPmHRU1/CJP3QajSt0TQ.OX/tcHfwnj1BhhA0/mvnFPpfxDbvyey'
WHERE username = 'admin';
