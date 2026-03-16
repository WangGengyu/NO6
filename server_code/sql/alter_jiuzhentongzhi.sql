-- 修改就诊通知表结构，添加新字段
ALTER TABLE `jiuzhentongzhi`
ADD COLUMN `yuyuebianhao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '预约编号',
ADD COLUMN `tongzhileixing` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知类型',
ADD COLUMN `tongzhineirong` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知内容',
ADD COLUMN `tongzhistatus` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '通知状态',
ADD COLUMN `shibaiyuanyin` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '失败原因',
ADD COLUMN `chongshishijian` datetime DEFAULT NULL COMMENT '重试时间',
ADD COLUMN `shifouyidu` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '是否已读';
