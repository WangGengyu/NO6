package com.cl.controller;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.NoticeService;
import com.cl.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 通知管理
 * 后端接口
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 获取发送失败的通知列表
     */
    @RequestMapping("/failed/list")
    public R getFailedNotices() {
        List<JiuzhentongzhiEntity> failedNotices = noticeService.getFailedNotices();
        return R.ok().put("data", failedNotices);
    }

    /**
     * 重试发送失败的通知
     */
    @RequestMapping("/retry")
    public R retrySendNotice(@RequestParam Long noticeId) {
        boolean success = noticeService.retrySendNotice(noticeId);
        if (success) {
            return R.ok("重试发送成功");
        } else {
            return R.error("重试发送失败");
        }
    }
}
