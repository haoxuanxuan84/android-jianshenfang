-- 健身房预约系统 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS jianshenfang DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE jianshenfang;

-- 1. 用户表
DROP TABLE IF EXISTS `reservation`;
DROP TABLE IF EXISTS `course_schedule`;
DROP TABLE IF EXISTS `announcement`;
DROP TABLE IF EXISTS `course`;
DROP TABLE IF EXISTS `coach`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `gender` TINYINT DEFAULT 0 COMMENT '0未知 1男 2女',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 课程表
CREATE TABLE `course` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `cover_image` VARCHAR(255) DEFAULT NULL,
    `duration` INT DEFAULT 60 COMMENT '时长(分钟)',
    `difficulty` TINYINT DEFAULT 1 COMMENT '1初级 2中级 3高级',
    `calorie` INT DEFAULT 0 COMMENT '预估消耗卡路里',
    `status` TINYINT DEFAULT 1 COMMENT '0下架 1上架',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 教练表
CREATE TABLE `coach` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `avatar` VARCHAR(255) DEFAULT NULL,
    `specialty` VARCHAR(255) DEFAULT NULL,
    `description` TEXT,
    `experience` INT DEFAULT 0 COMMENT '教龄(年)',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 排课表
CREATE TABLE `course_schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `course_id` BIGINT NOT NULL,
    `coach_id` BIGINT NOT NULL,
    `start_time` DATETIME NOT NULL,
    `end_time` DATETIME NOT NULL,
    `location` VARCHAR(100) DEFAULT NULL,
    `max_capacity` INT DEFAULT 20,
    `current_count` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1 COMMENT '0取消 1可预约 2已满',
    PRIMARY KEY (`id`),
    KEY `idx_course_id` (`course_id`),
    KEY `idx_coach_id` (`coach_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 预约表
CREATE TABLE `reservation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `schedule_id` BIGINT NOT NULL,
    `status` TINYINT DEFAULT 1 COMMENT '0已取消 1已预约 2已完成',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `cancel_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_schedule_id` (`schedule_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 公告表
CREATE TABLE `announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==================== 初始化数据 ====================

-- 教练数据
INSERT INTO `coach` (`name`, `specialty`, `description`, `experience`) VALUES
('李强', '力量训练、增肌塑形', '国家一级健身教练，8年教学经验，擅长力量训练和体型管理', 8),
('王芳', '瑜伽、普拉提', '国际瑜伽联盟认证导师，专注于身心平衡训练', 6),
('张伟', '动感单车、搏击操', '资深团课教练，课堂氛围热情活力十足', 5),
('陈敏', '尊巴、有氧舞蹈', '明星教练，舞蹈专业出身，让健身充满乐趣', 4);

-- 课程数据（cover_image 为课程封面图片地址，可填完整 URL 或服务端相对路径）
INSERT INTO `course` (`name`, `description`, `cover_image`, `duration`, `difficulty`, `calorie`, `status`) VALUES
('流瑜伽', '通过流畅的体式转换提升身体柔韧性和力量，配合呼吸法达到身心放松的效果。适合所有水平的练习者。', 'https://img0.baidu.com/it/u=2236416547,1618918528&fm=253&fmt=auto&app=138&f=JPEG?w=850&h=800', 60, 1, 300, 1),
('动感单车', '在动感音乐的节奏中完成高强度的骑行训练，高效燃烧脂肪，提升心肺功能。', 'https://img0.baidu.com/it/u=3864815584,2048675247&fm=253&fmt=auto&app=120&f=JPEG?w=512&h=500', 45, 2, 500, 1),
('搏击操', '融合拳击、跆拳道等格斗动作的有氧训练，释放压力的同时全面锻炼身体。', 'https://img0.baidu.com/it/u=565376174,1931768632&fm=253&fmt=auto&app=138&f=JPEG?w=625&h=500', 50, 2, 450, 1),
('普拉提', '强化核心肌群，改善身体姿态，预防运动损伤。适合久坐办公人群。', 'https://img2.baidu.com/it/u=3007783317,3268430097&fm=253&fmt=auto&app=138&f=JPEG?w=667&h=500', 60, 1, 250, 1),
('力量训练', '使用自由重量和器械进行系统力量训练，增加肌肉含量，提高基础代谢。', 'https://img2.baidu.com/it/u=1287089484,2382185017&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=1067', 60, 3, 400, 1),
('尊巴舞', '融合拉丁舞和有氧运动，在欢快的舞步中燃烧卡路里，是最好玩的减肥方式。', 'https://img0.baidu.com/it/u=1112490192,2653914009&fm=253&fmt=auto&app=120&f=JPEG?w=667&h=500', 50, 1, 380, 1);

-- 排课数据（未来一周的课程安排）
INSERT INTO `course_schedule` (`course_id`, `coach_id`, `start_time`, `end_time`, `location`, `max_capacity`, `current_count`, `status`) VALUES
(1, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '08:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '09:00:00' HOUR_SECOND, 'A区-瑜伽室', 20, 3, 1),
(2, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '10:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '10:45:00' HOUR_SECOND, 'B区-单车房', 15, 8, 1),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '14:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '14:50:00' HOUR_SECOND, 'C区-综合操厅', 25, 10, 1),
(4, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '09:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '10:00:00' HOUR_SECOND, 'A区-瑜伽室', 18, 5, 1),
(5, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '15:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '16:00:00' HOUR_SECOND, 'D区-力量区', 10, 6, 1),
(6, 4, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '18:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '18:50:00' HOUR_SECOND, 'C区-综合操厅', 30, 12, 1),
(1, 2, DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL '08:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL '09:00:00' HOUR_SECOND, 'A区-瑜伽室', 20, 2, 1),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL '19:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 3 DAY) + INTERVAL '19:50:00' HOUR_SECOND, 'C区-综合操厅', 25, 0, 1),
(5, 1, DATE_ADD(CURDATE(), INTERVAL 4 DAY) + INTERVAL '10:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 4 DAY) + INTERVAL '11:00:00' HOUR_SECOND, 'D区-力量区', 10, 4, 1),
(2, 3, DATE_ADD(CURDATE(), INTERVAL 4 DAY) + INTERVAL '17:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 4 DAY) + INTERVAL '17:45:00' HOUR_SECOND, 'B区-单车房', 15, 0, 1),
(4, 2, DATE_ADD(CURDATE(), INTERVAL 5 DAY) + INTERVAL '09:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 5 DAY) + INTERVAL '10:00:00' HOUR_SECOND, 'A区-瑜伽室', 18, 0, 1),
(6, 4, DATE_ADD(CURDATE(), INTERVAL 5 DAY) + INTERVAL '18:00:00' HOUR_SECOND, DATE_ADD(CURDATE(), INTERVAL 5 DAY) + INTERVAL '18:50:00' HOUR_SECOND, 'C区-综合操厅', 30, 0, 1);

-- 公告数据
INSERT INTO `announcement` (`title`, `content`) VALUES
('端午节课程调整通知', '端午节期间（6月22日-24日），团体课程时间有所调整。具体安排：6月22日所有课程正常进行，6月23日-24日仅保留上午课程。请各位会员合理安排训练时间。'),
('新课程上线：尊巴舞', '好消息！即日起新增尊巴舞课程，由明星教练陈敏老师授课。融合拉丁舞和有氧运动，让你在欢快的音乐中轻松减脂。每周二、四、六晚18:00开课，欢迎预约体验！'),
('健身房设备升级完成', '本月初进行的设备升级工作已全部完成，新增了4台跑步机、2台椭圆机和1套史密斯机。D区力量训练区域也进行了重新规划，欢迎大家前来体验。');
