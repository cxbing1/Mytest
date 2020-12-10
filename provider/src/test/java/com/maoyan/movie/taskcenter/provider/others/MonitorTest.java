package com.maoyan.movie.taskcenter.provider.others;

import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.AppBootstrap;
import com.maoyan.movie.taskcenter.biz.monitor.ITaskCenterMonitorBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorChartData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorLineData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorQueryParam;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Author wuwenliang
 * @Date 2020/11/27 下午3:45
 * @Email wuwenliang02@maoyan.com
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = { AppBootstrap.class }, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class MonitorTest {

    private static final int SIMPLE_TASK_ID = 23;

    private static final Map<String, String> TEST_REPORT_DATA1 = new HashMap<String, String>() {
        {
            put("channelId", "1");
        }
    };

    private static final Map<String, String> TEST_REPORT_DATA2 = new HashMap<String, String>() {
        {
            put("channelId", "70001");
        }
    };

    @Resource
    private ITaskCenterMonitorBiz taskCenterMonitorBiz;
    @Resource
    protected ITaskBiz taskBiz;

    @Test
    public void test_falcon_monitor() {
        Task task = taskBiz.getTask(SIMPLE_TASK_ID);
        Map<String, Set<String>> matchDimensionMap = new HashMap<>();
        for (Map.Entry<String, String> entry : TEST_REPORT_DATA1.entrySet()) {
            matchDimensionMap.put(entry.getKey(), Sets.newHashSet(entry.getValue()));
        }

        MonitorReportData reportData = new MonitorReportData(TaskCenterMonitorTypeEnum.TASK_COMPLETED_COUNT, task, TEST_REPORT_DATA1);
        taskCenterMonitorBiz.reportMonitorData(reportData);

        long now = System.currentTimeMillis();
        MonitorQueryParam queryParam = new MonitorQueryParam(task, TaskCenterMonitorTypeEnum.TASK_COMPLETED_COUNT, matchDimensionMap, "channelId", now - 5000, now);
        MonitorChartData monitorChartData = taskCenterMonitorBiz.queryMonitorData(queryParam);
        Assert.assertNotNull("falcon monitor graph data is null", monitorChartData);
        Assert.assertTrue("falcon monitor line data is empty", CollectionUtils.isNotEmpty(monitorChartData.getLineDataList()));
        MonitorLineData monitorLineData = monitorChartData.getLineDataList().get(monitorChartData.getLineDataList().size() - 1);
        Assert.assertTrue("falcon monitor dot data is empty", CollectionUtils.isNotEmpty(monitorLineData.getDots()));
        Assert.assertEquals("falcon monitor dot data's value is not expected", 1, monitorLineData.getDots().get(0).getValue(), 0.0);
    }
}
