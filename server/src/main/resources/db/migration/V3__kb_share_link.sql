CREATE TABLE IF NOT EXISTS kb_share_link (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  kb_id BIGINT NOT NULL,
  token VARCHAR(64) NOT NULL UNIQUE,
  expires_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL,
  INDEX idx_kb_share_kb (kb_id),
  INDEX idx_kb_share_token (token)
);
