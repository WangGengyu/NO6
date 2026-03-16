package com.cl.task;

import com.cl.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 通知定时任务
 * 用于定时发送待发送的通知和重试失败的通知
 */
@Component
public class NotificationTask {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTask.class);

    @Autowired
    private NotificationService notificationService;

    /**
     * 每分钟检查并发送待发送的通知
     * 检查计划发送时间已到但还未发送的通知
     */
    @Scheduled(cron = "0 * * * * ?")
    public void sendPendingNotifications() {
        logger.info("开始执行待发送通知任务，时间：{}" , new Date());
        try {
            int count = notificationService.sendPendingNotifications();
            logger.info("待发送通知任务执行完成，成功发送 {} 条通知", count);
        } catch (Exception e) {
            logger.error("待发送通知任务执行失败：", e);
        }
    }

    /**
     * 每5分钟重试发送失败的通知
     * 只重试失败次数少于3次的通知
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void retryFailedNotifications() {
        logger.info("开始执行失败通知重试任务，时间：{}" , new Date());
        try {
            int count = notificationService.retryFailedNotifications();
            logger.info("失败通知重试任务执行完成，成功重发 {} 条通知", count);
        } catch (Exception e) {
            logger.error("失败通知重试任务执行失败：", e);
        }
    }
}
