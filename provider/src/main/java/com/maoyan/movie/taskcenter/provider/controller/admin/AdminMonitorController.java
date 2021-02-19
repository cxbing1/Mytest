package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.biz.monitor.ITaskCenterMonitorBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorChartData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorQueryParam;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/taskcenter/monitor/")
public class AdminMonitorController {

    private static Logger LOGGER = LoggerFactory.getLogger(AdminMonitorController.class);

    @Value("${monitor.falcon.endpoint}")
    private String falconEndpoint;

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private ITaskCenterMonitorBiz taskCenterMonitorBiz;

    /**
     * 查询任务的监控图表数据
     * @param taskId
     * @param monitorType
     * @param dimensionValuesString
     * @param groupBy
     * @param startTime 开始时间，毫秒数
     * @param endTime 结束时间，毫秒数
     * @return
     */
    @RequestMapping(value = "chart/data.json", method = RequestMethod.GET)
    public ApiResponse getTaskMonitorChartData(@RequestParam("taskId") Integer taskId,
                                               @RequestParam("monitorType") Integer monitorType,
                                               @RequestParam(value = "dimensionValues", required = false, defaultValue = "") String dimensionValuesString,
                                               @RequestParam(value = "groupBy", required = false, defaultValue = "") String groupBy,
                                               @RequestParam("startTime") Long startTime,
                                               @RequestParam("endTime") Long endTime) {
        Task task = taskBiz.getTask(taskId);
        if (task == null) {
            throw new IllegalArgumentException("任务不存在");
        }
        Map<String, Set<String>> matchDimensionsMap = new HashMap<>();
        if (StringUtils.isNotBlank(dimensionValuesString)) {
            String[] dimensionValuesStringArray = dimensionValuesString.split(";");
            for (String dimensionValues : dimensionValuesStringArray) {
                int index = StringUtils.indexOf(dimensionValues, "=");
                if (index < 0) {
                    continue;
                }
                String key = dimensionValues.substring(0, index);
                String values = dimensionValues.substring(index + 1);
                String[] valueArray = values.split(",");
                for (String value : valueArray) {
                    Set<String> matchDimensionValues = matchDimensionsMap.get(key);
                    if (CollectionUtils.isEmpty(matchDimensionValues)) {
                        matchDimensionsMap.put(key, Sets.newHashSet(value));
                    } else {
                        matchDimensionValues.add(value);
                    }
                }
            }
        }
        MonitorQueryParam queryParam = new MonitorQueryParam(
                task,
                TaskCenterMonitorTypeEnum.getByCode(monitorType),
                matchDimensionsMap,
                groupBy,
                startTime / 1000,
                endTime / 1000
        );
        MonitorChartData monitorChartData = taskCenterMonitorBiz.queryMonitorData(queryParam);
        return ApiResponse.buildSuccess(monitorChartData);
    }

    /**
     * 查询任务的监控维度的元数据
     * @param monitorType
     * @return
     */
    @RequestMapping(value = "dimension/metas.json", method = RequestMethod.GET)
    public ApiResponse getTaskMonitorDimensionMetas(@Param("monitorType") Integer monitorType) {
        Map<String, Set<String>> monitorDimensions = taskCenterMonitorBiz.getMonitorDimensions(TaskCenterMonitorTypeEnum.getByCode(monitorType));
        Map<String, List<String>> sortedResult = monitorDimensions.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> {
            List<String> tagValues = Lists.newArrayList(entry.getValue());
            if (tagValues.stream().allMatch(StringUtils::isNumeric)) {
                tagValues.sort(Comparator.comparingLong(Long::parseLong));
            } else {
                tagValues.sort(String::compareTo);
            }
            return tagValues;
        }));
        return ApiResponse.buildSuccess(sortedResult);
    }

    /**
     * 通用查询监控图表数据
     * @param dimensionValuesString
     * @param groupBy
     * @param startTime 开始时间，毫秒数
     * @param endTime 结束时间，毫秒数
     * @return
     */
    @RequestMapping(value = "custom/chart/data.json", method = RequestMethod.GET)
    public ApiResponse getCustomMonitorChartData(@RequestParam("endpoint") String endpoint,
                                               @RequestParam("metric") String metric,
                                               @RequestParam(value = "dimensionValues", required = false, defaultValue = "") String dimensionValuesString,
                                               @RequestParam(value = "groupBy", required = false, defaultValue = "") String groupBy,
                                               @RequestParam("startTime") Long startTime,
                                               @RequestParam("endTime") Long endTime) {
        Transaction transaction = Cat.newTransaction("Business.Monitor", "chart");
        try {
            Map<String, Set<String>> matchDimensionsMap = new HashMap<>();
            if (StringUtils.isNotBlank(dimensionValuesString)) {
                String[] dimensionValuesStringArray = dimensionValuesString.split(";");
                for (String dimensionValues : dimensionValuesStringArray) {
                    int index = StringUtils.indexOf(dimensionValues, "=");
                    if (index < 0) {
                        continue;
                    }
                    String key = dimensionValues.substring(0, index);
                    String values = dimensionValues.substring(index + 1);
                    String[] valueArray = values.split(",");
                    for (String value : valueArray) {
                        Set<String> matchDimensionValues = matchDimensionsMap.get(key);
                        if (CollectionUtils.isEmpty(matchDimensionValues)) {
                            matchDimensionsMap.put(key, Sets.newHashSet(value));
                        } else {
                            matchDimensionValues.add(value);
                        }
                    }
                }
            }
            MonitorChartData monitorChartData = taskCenterMonitorBiz.queryCustomMonitorData(endpoint, metric,
                    matchDimensionsMap, groupBy, startTime / 1000, endTime / 1000);
            transaction.setSuccessStatus();
            return ApiResponse.buildSuccess(monitorChartData);
        } finally {
            transaction.complete();
        }
    }

    /**
     * 通用查询监控的元数据
     *
     * @return
     */
    @RequestMapping(value = "custom/dimension/metas.json", method = RequestMethod.GET)
    public ApiResponse getCustomMonitorDimensionMetas(@Param("endpoint") String endpoint, @Param("metric") String metric) {
        Map<String, Set<String>> monitorDimensions = taskCenterMonitorBiz.getCustomMonitorDimensions(endpoint, metric);
        Map<String, List<String>> sortedResult = monitorDimensions.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> {
            List<String> tagValues = Lists.newArrayList(entry.getValue());
            if (tagValues.stream().allMatch(StringUtils::isNumeric)) {
                tagValues.sort(Comparator.comparingLong(Long::parseLong));
            } else {
                tagValues.sort(String::compareTo);
            }
            return tagValues;
        }));
        sortedResult.remove("cityId");
        return ApiResponse.buildSuccess(sortedResult);
    }
}
