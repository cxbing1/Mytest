package com.maoyan.movie.taskcenter.provider.thrift;

import com.alibaba.excel.EasyExcel;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import javax.annotation.Resource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Author wuwenliang
 * @Date 2020/6/29 下午2:03
 * @Email wuwenliang02@maoyan.com
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class UserEventImportTest {

    @Resource
    private IUserEventAdapter userEventAdapter;

    @Test
    public void replayTest() {
        String fileName = "/Users/wuwenliang/Downloads/wangke991823691.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        EasyExcel.read(fileName, UserEventExcelData.class, new UserEventExcelDataListener(userEventAdapter)).sheet().doRead();

    }
}
