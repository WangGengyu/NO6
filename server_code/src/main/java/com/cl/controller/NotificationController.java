package com.cl.controller;

import java.util.*;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.TongzhijiluEntity;
import com.cl.service.NotificationService;
import com.cl.service.TongzhijiluService;
import com.cl.utils.R;

import org.apache.commons.lang3.StringUtils;

/**
 * 用户通知接口
 * 用于用户接收和查看通知
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    /**
     * 检查用户登录状态
     * @param request HTTP请求
     * @return 如果未登录返回错误信息，已登录返回null
     */
    private R checkLoginStatus(HttpServletRequest request) {
        Object tableNameObj = request.getSession().getAttribute("tableName");
        Object usernameObj = request.getSession().getAttribute("username");
        
        if (tableNameObj == null || usernameObj == null) {
            return R.error(401, "用户未登录或登录已过期，请重新登录");
        }
        
        return null;
    }

    /**
     * 获取用户的通知列表
     */
    @RequestMapping("/myNotifications")
    public R myNotifications(HttpServletRequest request) {
        R loginCheck = checkLoginStatus(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        
        String tableName = request.getSession().getAttribute("tableName").toString();
        String zhanghao = (String) request.getSession().getAttribute("username");
        
        if (!"yonghu".equals(tableName)) {
            return R.error("只有用户可以查看通知");
        }
        
        List<TongzhijiluEntity> list = notificationService.getUserNotifications(zhanghao);
        return R.ok().put("data", list);
    }

    /**
     * 标记通知为已接收
     */
    @RequestMapping("/receive/{id}")
    @SysLog("用户接收通知")
    public R receiveNotification(@PathVariable("id") Long id, HttpServletRequest request) {
        R loginCheck = checkLoginStatus(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        
        String tableName = request.getSession().getAttribute("tableName").toString();
        String zhanghao = (String) request.getSession().getAttribute("username");
        
        if (!"yonghu".equals(tableName)) {
            return R.error("只有用户可以接收通知");
        }
        
        // 验证通知是否属于当前用户
        TongzhijiluEntity notification = tongzhijiluService.selectById(id);
        if (notification == null) {
            return R.error("通知不存在");
        }
        
        if (!zhanghao.equals(notification.getZhanghao())) {
            return R.error("无权操作此通知");
        }
        
        boolean result = notificationService.markAsReceived(id);
        if (result) {
            return R.ok("接收成功");
        }
        return R.error("接收失败");
    }

    /**
     * 批量标记通知为已接收
     */
    @RequestMapping("/receiveBatch")
    @Transactional
    @SysLog("用户批量接收通知")
    public R receiveBatch(@RequestBody Long[] ids, HttpServletRequest request) {
        R loginCheck = checkLoginStatus(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        
        String tableName = request.getSession().getAttribute("tableName").toString();
        String zhanghao = (String) request.getSession().getAttribute("username");
        
        if (!"yonghu".equals(tableName)) {
            return R.error("只有用户可以接收通知");
        }
        
        int successCount = 0;
        for (Long id : ids) {
            TongzhijiluEntity notification = tongzhijiluService.selectById(id);
            if (notification != null && zhanghao.equals(notification.getZhanghao())) {
                if (notificationService.markAsReceived(id)) {
                    successCount++;
                }
            }
        }
        
        return R.ok("成功接收 " + successCount + " 条通知");
    }

    /**
     * 获取用户未接收的通知数量
     */
    @RequestMapping("/unreadCount")
    public R unreadCount(HttpServletRequest request) {
        R loginCheck = checkLoginStatus(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        
        String tableName = request.getSession().getAttribute("tableName").toString();
        String zhanghao = (String) request.getSession().getAttribute("username");
        
        if (!"yonghu".equals(tableName)) {
            return R.ok().put("data", 0);
        }
        
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhanghao", zhanghao)
               .eq("jieshouzhuangtai", 0)
               .eq("fasongzhuangtai", 1);
        
        int count = tongzhijiluService.selectCount(wrapper);
        return R.ok().put("data", count);
    }

    /**
     * 获取通知详情
     */
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id, HttpServletRequest request) {
        R loginCheck = checkLoginStatus(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        
        String tableName = request.getSession().getAttribute("tableName").toString();
        String zhanghao = (String) request.getSession().getAttribute("username");
        
        if (!"yonghu".equals(tableName)) {
            return R.error("只有用户可以查看通知详情");
        }
        
        TongzhijiluEntity notification = tongzhijiluService.selectById(id);
        if (notification == null) {
            return R.error("通知不存在");
        }
        
        if (!zhanghao.equals(notification.getZhanghao())) {
            return R.error("无权查看此通知");
        }
        
        // 如果通知已发送但未接收，自动标记为已接收
        if (notification.getFasongzhuangtai() == 1 && notification.getJieshouzhuangtai() == 0) {
            notificationService.markAsReceived(id);
            notification = tongzhijiluService.selectById(id);
        }
        
        return R.ok().put("data", notification);
    }
}
