package com.maoyan.movie.taskcenter.provider.thrift;

import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.user.impl.merge.UserAssetMergeProcessor;
import javax.annotation.Resource;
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

    @Test
    public void test_Merge() {
        userAssetMergeProcessor.mergeAsset(12345L, 12346L);
    }
}
