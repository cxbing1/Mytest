package com.maoyan.movie.taskcenter.provider.thrift;

import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.user.impl.delete.UserAssetDeleteProcessor;
import javax.annotation.Resource;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午5:41
 * @Email wuwenliang02@maoyan.com
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class })
public class DeleteAssetTest {

    @Resource
    private UserAssetDeleteProcessor userAssetDeleteProcessor;

    @Test
    public void test_DeleteAsset() {
        boolean deleteSuccess = userAssetDeleteProcessor.deleteUserAssetBeforeTime(5016742742L, 1607011200000L);
        Assert.assertTrue(deleteSuccess);
    }
}
