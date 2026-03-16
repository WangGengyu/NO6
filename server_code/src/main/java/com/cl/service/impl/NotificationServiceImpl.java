package com.cl.service.impl;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.NotificationService;
import com.cl.service.TongzhijiluService;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Override
    @Transactional
    public boolean createNotificationsForAppointment(YishengyuyueEntity yuyue) {
        try {
            Date yuyueTime = yuyue.getYuyueshijian();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            // 1. 创建预约成功通知（立即发送）
            TongzhijiluEntity successNotification = new TongzhijiluEntity<>();
            successNotification.setYuyuebianhao(yuyue.getYuyuebianhao());
            successNotification.setTongzhileixing(1);
            successNotification.setZhanghao(yuyue.getZhanghao());
            successNotification.setYishengzhanghao(yuyue.getYishengzhanghao());
            successNotification.setTongzhineirong(String.format(
                "您的预约已成功！预约编号：%s，预约时间：%s，医生账号：%s",
                yuyue.getYuyuebianhao(),
                sdf.format(yuyueTime),
                yuyue.getYishengzhanghao()
            ));
            successNotification.setJihuafasongshijian(new Date());
            successNotification.setFasongzhuangtai(0);
            successNotification.setJieshouzhuangtai(0);
            successNotification.setChongshicishu(0);
            tongzhijiluService.insert(successNotification);
            
            // 立即发送预约成功通知
            sendNotification(successNotification);
            
            // 2. 创建就诊前一天提醒
            Calendar dayBefore = Calendar.getInstance();
            dayBefore.setTime(yuyueTime);
            dayBefore.add(Calendar.DAY_OF_MONTH, -1);
            
            TongzhijiluEntity dayBeforeNotification = new TongzhijiluEntity<>();
            dayBeforeNotification.setYuyuebianhao(yuyue.getYuyuebianhao());
            dayBeforeNotification.setTongzhileixing(2);
            dayBeforeNotification.setZhanghao(yuyue.getZhanghao());
            dayBeforeNotification.setYishengzhanghao(yuyue.getYishengzhanghao());
            dayBeforeNotification.setTongzhineirong(String.format(
                "提醒：您明天（%s）有预约就诊，请准时前往。预约编号：%s",
                sdf.format(yuyueTime),
                yuyue.getYuyuebianhao()
            ));
            dayBeforeNotification.setJihuafasongshijian(dayBefore.getTime());
            dayBeforeNotification.setFasongzhuangtai(0);
            dayBeforeNotification.setJieshouzhuangtai(0);
            dayBeforeNotification.setChongshicishu(0);
            tongzhijiluService.insert(dayBeforeNotification);
            
            // 3. 创建就诊当天提醒
            Calendar dayOf = Calendar.getInstance();
            dayOf.setTime(yuyueTime);
            dayOf.add(Calendar.HOUR_OF_DAY, -2); // 就诊前2小时提醒
            
            TongzhijiluEntity dayOfNotification = new TongzhijiluEntity<>();
            dayOfNotification.setYuyuebianhao(yuyue.getYuyuebianhao());
            dayOfNotification.setTongzhileixing(3);
            dayOfNotification.setZhanghao(yuyue.getZhanghao());
            dayOfNotification.setYishengzhanghao(yuyue.getYishengzhanghao());
            dayOfNotification.setTongzhineirong(String.format(
                "提醒：您今天（%s）有预约就诊，请提前准备。预约编号：%s",
                sdf.format(yuyueTime),
                yuyue.getYuyuebianhao()
            ));
            dayOfNotification.setJihuafasongshijian(dayOf.getTime());
            dayOfNotification.setFasongzhuangtai(0);
            dayOfNotification.setJieshouzhuangtai(0);
            dayOfNotification.setChongshicishu(0);
            tongzhijiluService.insert(dayOfNotification);
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean sendNotification(TongzhijiluEntity notification) {
        try {
            // 模拟发送通知的逻辑
            // 实际项目中这里可以调用短信接口、推送服务等
            boolean sendSuccess = simulateSend(notification);
            
            if (sendSuccess) {
                notification.setFasongzhuangtai(1);
                notification.setFasongshijian(new Date());
                notification.setShibaiyuanyin(null);
            } else {
                notification.setFasongzhuangtai(2);
                notification.setShibaiyuanyin("发送失败，网络异常");
            }
            
            tongzhijiluService.updateById(notification);
            return sendSuccess;
        } catch (Exception e) {
            notification.setFasongzhuangtai(2);
            notification.setShibaiyuanyin(e.getMessage());
            tongzhijiluService.updateById(notification);
            return false;
        }
    }
    
    /**
     * 模拟发送通知
     * 实际项目中替换为真实的短信/推送服务调用
     */
    private boolean simulateSend(TongzhijiluEntity notification) {
        // 模拟发送，95%成功率
        return Math.random() > 0.05;
    }

    @Override
    public int sendPendingNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 0)
               .le("jihuafasongshijian", new Date())
               .orderBy("jihuafasongshijian", true);
        
        List<TongzhijiluEntity> pendingList = tongzhijiluService.selectList(wrapper);
        int successCount = 0;
        
        for (TongzhijiluEntity notification : pendingList) {
            if (sendNotification(notification)) {
                successCount++;
            }
        }
        
        return successCount;
    }

    @Override
    public int retryFailedNotifications() {
        List<TongzhijiluEntity> failedList = tongzhijiluService.selectFailedNotifications();
        int successCount = 0;
        
        for (TongzhijiluEntity notification : failedList) {
            // 增加重试次数
            notification.setChongshicishu(notification.getChongshicishu() + 1);
            
            if (sendNotification(notification)) {
                successCount++;
            }
        }
        
        return successCount;
    }

    @Override
    public boolean markAsReceived(Long notificationId) {
        return tongzhijiluService.updateReceiveStatus(notificationId, 1);
    }

    @Override
    public List<TongzhijiluEntity> getUserNotifications(String zhanghao) {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhanghao", zhanghao)
               .orderBy("addtime", false);
        return tongzhijiluService.selectList(wrapper);
    }
}
