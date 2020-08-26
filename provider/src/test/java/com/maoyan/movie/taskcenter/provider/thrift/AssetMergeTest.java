package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.maoyan.media.tools.xmpub.XmPubUtils;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.user.impl.merge.UserAssetMergeProcessor;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeFailedRecord;
import com.maoyan.movie.taskcenter.service.user.IMergeFailedRecordService;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import javax.annotation.Resource;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Author wuwenliang
 * @Date 2020/7/1 下午6:28
 * @Email wuwenliang02@maoyan.com
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class })
public class AssetMergeTest {

    @Resource
    private UserAssetMergeProcessor userAssetMergeProcessor;

    @Resource
    private IMergeFailedRecordService mergeFailedRecordService;

    @Test
    @Ignore
    public void test_Merge() {
        Long sourceUserId = 2210268607L;
        Long targetUserId = 2210268608L;
        try {
            Preconditions.checkArgument(sourceUserId > 0, "sourceUserId must be positive");
            Preconditions.checkArgument(targetUserId > 0, "targetUserId must be positive");
        } catch (Exception e) {
            System.out.println(ConsumeStatus.CONSUME_SUCCESS);
            return;
        }

        try {
            userAssetMergeProcessor.mergeAsset(sourceUserId, targetUserId);
        } catch (Exception e) {
            MergeFailedRecord mergeFailedRecord = new MergeFailedRecord();
            mergeFailedRecord.setSourceUserId(sourceUserId);
            mergeFailedRecord.setTargetUserId(targetUserId);
            mergeFailedRecord.setFailedTimes(1);
            mergeFailedRecordService.recordFailed(mergeFailedRecord);

            XmPubUtils.getGroupPusher().pushToRoom("测试", 64047593932L);
            System.out.println(ConsumeStatus.RECONSUME_LATER);
            System.out.println(e.getMessage());
            return;
        }

        MergeFailedRecord mergeFailedRecord = mergeFailedRecordService.getByUser(sourceUserId, targetUserId);
        if (mergeFailedRecord != null) {
            mergeFailedRecordService.deleteRecord(mergeFailedRecord);
        }

        System.out.println(ConsumeStatus.CONSUME_SUCCESS);
    }
}
