package com.maoyan.movie.taskcenter.task;

import com.cip.crane.client.spring.annotation.Crane;
import com.maoyan.movie.taskcenter.biz.user.impl.merge.UserAssetMergeProcessor;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeRecord;
import java.time.LocalDate;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 资产融合任务
 *
 * @Author wuwenliang
 * @Date 2020/7/3 上午11:31
 * @Email wuwenliang02@maoyan.com
 */
@Component
public class MergeAssetTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(MergeAssetTask.class);

    @Autowired
    private UserAssetMergeProcessor userAssetMergeProcessor;

    /**
     * 3:00至5:10每5分钟执行一次，重试中途失败的融合
     * @param date
     */
    @Crane("MergeAssetTask.retryMerge")
    public void retryMerge(String date) {
        LOGGER.info("retryMerge start..., date: {}", date);

        if (StringUtils.isBlank(date)) {
            date = LocalDate.now().toString();
        }
        Map<String, MergeRecord> mergeRecordMap = userAssetMergeProcessor.getMergeRecordOnDate(date);
        String finalDate = date;
        mergeRecordMap.values().forEach((mergeRecord) -> {
            userAssetMergeProcessor.mergeProcess(mergeRecord, finalDate);
        });
    }
}
