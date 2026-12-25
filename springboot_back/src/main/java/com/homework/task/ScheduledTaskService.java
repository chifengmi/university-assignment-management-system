package com.homework.task;

import com.homework.service.HomeworkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务服务
 *
 * 负责系统级自动化操作：
 *  - 每分钟扫描一次，将已过 deadline 但仍为"已发布"状态的作业自动截止
 *  - 避免依赖人工手动点击"截止"按钮
 */
@Slf4j
@Component
public class ScheduledTaskService {

    @Autowired
    private HomeworkService homeworkService;

    /**
     * 自动截止过期作业
     * 每分钟执行一次，扫描 deadline < NOW() 且 status = 1 的作业，将其状态改为 2（已截止）
     */
    @Scheduled(fixedRate = 60000)
    public void autoCloseExpiredHomework() {
        try {
            int count = homeworkService.autoCloseExpired();
            if (count > 0) {
                log.info("定时任务：自动截止了 {} 份过期作业", count);
            }
        } catch (Exception e) {
            log.error("定时任务【自动截止过期作业】执行失败", e);
        }
    }
}
