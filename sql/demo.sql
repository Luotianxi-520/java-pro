-- Fictional accounts only. PBKDF2-HMAC-SHA256, 600000 iterations, hex salt and key.
INSERT INTO users (username, password_hash, role) VALUES
('student_a', 'pbkdf2_sha256$600000$5e730a2989056acf3689eaafeffd6ea9$30c03c4c8c9c938e0ac4085c3ed0a6f2dace3bb63b081ba116675db626cbdcb9', 'STUDENT'),
('student_b', 'pbkdf2_sha256$600000$f6203f620320bb54f51b43390a3e5e3b$82ce9e17cedeb42ec913feab5d50c1295fa9f4627e707d644f774fcf92753a77', 'STUDENT'),
('worker_a', 'pbkdf2_sha256$600000$413c40a8163dc1f8eaedf11ce7f912ab$46d2d6887dd088623ed42ceb28af9bd76baa1f12556b545fcf1f0b7c2e84adaa', 'WORKER'),
('worker_b', 'pbkdf2_sha256$600000$f0da5ae47844673bd19cf091bd7a5aca$b5a065db1aa65c53e8d5dcf2651372b7b764188f673daf14f55360e6fc3c477d', 'WORKER');
