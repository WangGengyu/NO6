package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.SyslogEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.impl.JiuzhentongzhiServiceImpl;
import com.cl.service.impl.SyslogServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class NoticeService {

    @Autowired
    private JiuzhentongzhiServiceImpl jiuzhentongzhiService;
    @Autowired
    private SyslogServiceImpl syslogService;

    /**
     * 发送预约成功通知
     * @param yishengyuyue 预约信息
     */
    public void sendAppointmentNotice(YishengyuyueEntity yishengyuyue) {
        // 发送预约成功通知
        sendNotice(yishengyuyue, "预约成功", "您的预约已成功提交，请按时就诊");
        
        // 发送就诊前提醒
        sendNotice(yishengyuyue, "就诊提醒", "您的预约时间为" + yishengyuyue.getYuyueshijian() + "，请提前15分钟到达医院");
        
        // 发送其他相关通知
        sendNotice(yishengyuyue, "就诊须知", "请携带身份证、医保卡等相关证件，祝您就诊顺利");
    }

    /**
     * 发送通知
     * @param yishengyuyue 预约信息
     * @param title 通知标题
     * @param content 通知内容
     */
    private void sendNotice(YishengyuyueEntity yishengyuyue, String title, String content) {
        JiuzhentongzhiEntity notice = new JiuzhentongzhiEntity();
        // 生成通知编号
        notice.setTongzhibianhao("NT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8));
        notice.setYuyuebianhao(yishengyuyue.getYuyuebianhao());
        notice.setZhanghao(yishengyuyue.getZhanghao());
        notice.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        notice.setDianhua(yishengyuyue.getDianhua());
        notice.setShouji(yishengyuyue.getShouji());
        notice.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        notice.setTongzhileixing(title);
        notice.setTongzhineirong(content);
        notice.setTongzhishijian(new Date());
        notice.setShifouyidu("否");
        
        // 保存通知记录
        jiuzhentongzhiService.insert(notice);
        
        // 记录系统日志：通知创建
        recordSysLog("通知管理", "创建通知", "通知编号：" + notice.getTongzhibianhao() + "，类型：" + title);
        
        // 这里可以添加实际的通知发送逻辑，如短信、邮件等
        // 模拟发送通知
        boolean sendSuccess = simulateSendNotice(notice);
        
        if (!sendSuccess) {
            // 发送失败，记录失败信息
            notice.setTongzhistatus("失败");
            notice.setShibaiyuanyin("模拟发送失败");
            jiuzhentongzhiService.updateById(notice);
            // 记录系统日志：通知发送失败
            recordSysLog("通知管理", "发送通知失败", "通知编号：" + notice.getTongzhibianhao() + "，原因：模拟发送失败");
        } else {
            notice.setTongzhistatus("成功");
            jiuzhentongzhiService.updateById(notice);
            // 记录系统日志：通知发送成功
            recordSysLog("通知管理", "发送通知成功", "通知编号：" + notice.getTongzhibianhao() + "，类型：" + title);
        }
    }

    /**
     * 模拟发送通知
     * @param notice 通知信息
     * @return 是否发送成功
     */
    private boolean simulateSendNotice(JiuzhentongzhiEntity notice) {
        // 这里可以添加实际的通知发送逻辑
        // 模拟90%的成功率
        return Math.random() > 0.1;
    }

    /**
     * 重试发送失败的通知
     * @param noticeId 通知ID
     * @return 是否重试成功
     */
    public boolean retrySendNotice(Long noticeId) {
        JiuzhentongzhiEntity notice = jiuzhentongzhiService.selectById(noticeId);
        if (notice != null && "失败".equals(notice.getTongzhistatus())) {
            // 记录系统日志：开始重试通知
            recordSysLog("通知管理", "重试通知", "通知编号：" + notice.getTongzhibianhao());
            
            // 模拟发送通知
            boolean sendSuccess = simulateSendNotice(notice);
            
            if (sendSuccess) {
                notice.setTongzhistatus("成功");
                notice.setChongshishijian(new Date());
                jiuzhentongzhiService.updateById(notice);
                // 记录系统日志：重试通知成功
                recordSysLog("通知管理", "重试通知成功", "通知编号：" + notice.getTongzhibianhao());
                return true;
            } else {
                // 记录系统日志：重试通知失败
                recordSysLog("通知管理", "重试通知失败", "通知编号：" + notice.getTongzhibianhao());
            }
        }
        return false;
    }

    /**
     * 获取发送失败的通知列表
     * @return 失败通知列表
     */
    public List<JiuzhentongzhiEntity> getFailedNotices() {
        return jiuzhentongzhiService.selectList(new com.baomidou.mybatisplus.mapper.EntityWrapper<JiuzhentongzhiEntity>()
                .eq("tongzhistatus", "失败"));
    }

    /**
     * 记录系统日志
     * @param operation 操作类型
     * @param method 操作方法
     * @param params 操作参数
     */
    private void recordSysLog(String operation, String method, String params) {
        SyslogEntity syslog = new SyslogEntity();
        syslog.setUsername("system");
        syslog.setOperation(operation);
        syslog.setMethod(method);
        syslog.setParams(params);
        syslog.setTime(0L);
        syslog.setIp("127.0.0.1");
        syslogService.insert(syslog);
    }
}
