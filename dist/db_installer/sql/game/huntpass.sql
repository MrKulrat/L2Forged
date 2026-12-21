DROP TABLE IF EXISTS `huntpass`;
CREATE TABLE IF NOT EXISTS `huntpass` (
  `account_name` varchar(45) NOT NULL DEFAULT '',
  `current_step` int NOT NULL DEFAULT 0,
  `points` int NOT NULL DEFAULT 0,
  `reward_step` int NOT NULL DEFAULT 0,
  `is_plus` tinyint(1) NOT NULL DEFAULT 0,
  `is_premium` tinyint(1) NOT NULL DEFAULT 0,
  `premium_reward_step` int NOT NULL DEFAULT 0,
  `sayha_points_available` int NOT NULL DEFAULT 0,
  `sayha_points_used` int NOT NULL DEFAULT 0,
  `unclaimed_reward` tinyint(1) NOT NULL DEFAULT 0,
  `weekly_points` int NOT NULL DEFAULT 0,
  `loop_reward_count` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`account_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
