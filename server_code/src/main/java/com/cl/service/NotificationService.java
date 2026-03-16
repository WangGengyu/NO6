package com.cl.service;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import java.util.Date;
import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService {
    
    /**
     * 预约成功后创建所有后续通知记录
     * @param yuyue 预约信息
     * @return 是否创建成功
     */
    boolean createNotificationsForAppointment(YishengyuyueEntity yuyue);
    
    /**
     * 发送通知
     * @param notification 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity notification);
    
    /**
     * 批量发送待发送的通知
     * @return 发送结果
     */
    int sendPendingNotifications();
    
    /**
     * 重试发送失败的通知
     * @return 重试结果
     */
    int retryFailedNotifications();
    
    /**
     * 标记通知为已接收
     * @param notificationId 通知ID
     * @return 是否成功
     */
    boolean markAsReceived(Long notificationId);
    
    /**
     * 获取用户的通知列表
     * @param zhanghao 用户账号
     * @return 通知列表
     */
    List<TongzhijiluEntity> getUserNotifications(String zhanghao);
}
