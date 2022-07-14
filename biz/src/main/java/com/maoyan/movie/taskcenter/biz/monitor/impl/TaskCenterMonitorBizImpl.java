package com.maoyan.movie.taskcenter.biz.monitor.impl;

import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.github.rholder.retry.RetryerBuilder;
import com.github.rholder.retry.StopStrategies;
import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.taskcenter.biz.monitor.ITaskCenterMonitorBiz;
import com.maoyan.movie.taskcenter.common.executor.BizExecutor;
import com.maoyan.movie.taskcenter.common.util.FalconUtils;
import static com.maoyan.movie.taskcenter.common.util.FalconUtils.MAX_COUNTERS_LIMIT;
import static com.maoyan.movie.taskcenter.common.util.FalconUtils.MAX_POINTERS_LIMIT;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorChartData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorDotData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorLineData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorQueryParam;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.monitor.falcon.FalconConfigInfoEnum;
import com.maoyan.movie.taskcenter.domain.monitor.falcon.FalconGraphData;
import com.maoyan.movie.taskcenter.domain.task.Task;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 通过falcon处理监控数据
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午4:30
 * @Email wuwenliang02@maoyan.com
 */
@Service("taskCenterMonitorBiz")
public class TaskCenterMonitorBizImpl implements ITaskCenterMonitorBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskCenterMonitorBizImpl.class);

    @Resource
    private Monitor monitor;

    @Value("${monitor.falcon.endpoint}")
    private String falconEndpoint;

    /**
     * key为endpoint+metric的键值对
     */
    private LoadingCache<Pair<String, String>, List<String>> countersInEndpointCache = CacheBuilder.newBuilder()
            .expireAfterWrite(7, TimeUnit.DAYS)
            .refreshAfterWrite(3, TimeUnit.MINUTES)
            .maximumSize(5000)
            .build(new CacheLoader<Pair<String, String>, List<String>>() {
                @Override
                public List<String> load(Pair<String, String> key) throws Exception {
                    return FalconUtils.getCounters(Lists.newArrayList(key.getLeft()), key.getRight(), MAX_COUNTERS_LIMIT);
                }

                @Override
                public ListenableFuture<List<String>> reload(Pair<String, String> key, List<String> oldValue) throws Exception {
                    LOGGER.info("reload counters, key: {}", key);
                    ListenableFutureTask<List<String>> task = ListenableFutureTask.create(() -> load(key));
                    BizExecutor.getThreadPool().execute(task);
                    return task;
                }
            });

    @Override
    public boolean reportMonitorData(MonitorReportData reportData) {
        Preconditions.checkNotNull(reportData, "reportData cannot be null");

        TaskCenterMonitorTypeEnum monitorType = reportData.getMonitorType();
        Map<String, String> dimensionsMap = reportData.getDimensionsMap();
        int count = reportData.getCount();

        Preconditions.checkNotNull(monitorType, "monitorType cannot be null");
        Preconditions.checkArgument(count > 0, "count must be positive");

        String metric = FalconConfigInfoEnum.getMetric(monitorType);
        if (metric == null) {
            metric = "task-center-unknown";
        }
        Map<String, String> tags = null;
        if (dimensionsMap != null) {
            tags = dimensionsMap;
        }

        Retryer<Void> retryer = RetryerBuilder.<Void>newBuilder()
                .retryIfRuntimeException()
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .build();
        try {
            String finalMetric = metric;
            Map<String, String> finalTags = tags;
            retryer.call(() -> {
                monitor.addNum(finalMetric, finalTags, count);
                return null;
            });

        } catch (ExecutionException | RetryException e) {
            LOGGER.error("addNum failed. key: {}, tags: {}, value: {}", metric, tags, count, e);
            return false;
        }

        return true;
    }

    @Override
    public MonitorChartData queryMonitorData(MonitorQueryParam queryParam) {
        Preconditions.checkNotNull(queryParam, "queryParam cannot be null");
        TaskCenterMonitorTypeEnum monitorType = queryParam.getMonitorType();
        String metric = FalconConfigInfoEnum.getMetric(monitorType);
        Preconditions.checkArgument(StringUtils.isNotBlank(metric), "metric cannot be blank");

        MonitorChartData result = new MonitorChartData();
        result.setChartName(monitorType.getTitle());
        result.setGroupBy(queryParam.getGroupBy());

        // 0.查询符合条件的endpoint
        List<String> completeEndpoints = getEndpoints(falconEndpoint);
        if (CollectionUtils.isEmpty(completeEndpoints)) {
            return result;
        }

        // 1.查询有效的counters
        Map<String, List<String>> endpointCountersMap = new ConcurrentHashMap<>(completeEndpoints.size());
        CountDownLatch countDownLatch = new CountDownLatch(completeEndpoints.size());
        for (String completeEndpoint : completeEndpoints) {
            Runnable runnable = () -> {
                // 1.1.查询metric所有的counters，本地缓存
                List<String> counters = getCounters(completeEndpoint, metric);
                if (CollectionUtils.isNotEmpty(counters)) {
                    // 1.2.根据查询参数筛选counters
                    Map<String, Set<String>> matchDimensionsMap = queryParam.getMatchDimensionsMap();
                    if (CollectionUtils.isEmpty(matchDimensionsMap.get("taskId"))) {
                        Task task = queryParam.getTask();
                        matchDimensionsMap.put("taskId", Sets.newHashSet(String.valueOf(task.getId())));
                    }
                    List<String> matchCounters = counters.stream().filter(counter -> {
                        Map<String, String> tagsFromCounter = FalconUtils.getTagsFromCounter(counter);
                        return tagsFromCounter.entrySet().stream().allMatch(entry -> {
                            Set<String> matchValues = matchDimensionsMap.get(entry.getKey());
                            return matchValues == null || matchValues.contains(entry.getValue());
                        });
                    }).collect(Collectors.toList());
                    endpointCountersMap.put(completeEndpoint, matchCounters);
                }
                countDownLatch.countDown();
            };
            BizExecutor.getThreadPool().execute(runnable);
        }
        try {
            countDownLatch.await(2000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            LOGGER.error("getCounters thread error", e);
            Thread.currentThread().interrupt();
        }

        // 2.查询监控数据
        Long startTimestamp = queryParam.getStartTimestamp();
        Long endTimestamp = queryParam.getEndTimestamp();
        List<FalconGraphData> graphDataList = FalconUtils.getGraphHistoryData(endpointCountersMap, startTimestamp, endTimestamp, "AVERAGE");

        // 3.以分组维度来聚合数据
        Map<String, List<FalconGraphData.FalconDotData>> groupGraphData = groupGraphData(queryParam.getGroupBy(), graphDataList);

        // 4.补充不同线的0值数据点
        List<Long> totalTimestamp = groupGraphData.values().stream()
                .flatMap(graphData -> graphData.stream().map(FalconGraphData.FalconDotData::getTimestamp))
                .distinct()
                .sorted(Long::compareTo)
                .collect(Collectors.toList());
        for (int i = 0; i < totalTimestamp.size(); i++) {
            Long timestamp = totalTimestamp.get(i);
            int finalIndex = i;
            groupGraphData.values().forEach(graphData -> {
                if (finalIndex > graphData.size() - 1) {
                    graphData.add(new FalconGraphData.FalconDotData(timestamp, 0D));
                } else {
                    FalconGraphData.FalconDotData dotData = graphData.get(finalIndex);
                    if (dotData.getTimestamp() > timestamp) {
                        graphData.add(finalIndex, new FalconGraphData.FalconDotData(timestamp, 0D));
                    }
                }
            });
        }

        List<MonitorLineData> lineDataList = groupGraphData.entrySet()
                .stream()
                .map(entry -> {
                    List<FalconGraphData.FalconDotData> value = entry.getValue();
                    List<MonitorDotData> dots = value.stream().map(d ->
                            new MonitorDotData(d.getTimestamp(), d.getValue())).collect(Collectors.toList());

                    MonitorLineData monitorLineData = new MonitorLineData();
                    monitorLineData.setTitle(entry.getKey());
                    monitorLineData.setDots(dots);
                    return monitorLineData;
                }).collect(Collectors.toList());

        result.setLineDataList(lineDataList);

        return result;
    }

    @Override
    public Map<String, Set<String>> getMonitorDimensions(TaskCenterMonitorTypeEnum monitorType) {
        Preconditions.checkNotNull(monitorType, "monitorType cannot be null");
        String metric = FalconConfigInfoEnum.getMetric(monitorType);
        Preconditions.checkArgument(StringUtils.isNotBlank(metric), "metric cannot be blank");

        List<String> completeEndpoints = getEndpoints(falconEndpoint);
        if (CollectionUtils.isEmpty(completeEndpoints)) {
            return Collections.emptyMap();
        }
        // 查询metric所有的counters
        List<String> counters = getCountersWithoutCache(completeEndpoints, metric);

        // counters中所有的tags作一个聚合
        Map<String, Set<String>> result = new HashMap<>(counters.size());
        for (String counter : counters) {
            Map<String, String> tagsFromCounter = FalconUtils.getTagsFromCounter(counter);
            for (Map.Entry<String, String> entry : tagsFromCounter.entrySet()) {
                Set<String> tagValues = result.get(entry.getKey());
                if (tagValues == null) {
                    tagValues = Sets.newHashSet(entry.getValue());
                    result.put(entry.getKey(), tagValues);
                } else {
                    tagValues.add(entry.getValue());
                }
            }
        }

        return result;
    }

    @Override
    public MonitorChartData queryCustomMonitorData(String endpoint, String metric, Map<String, Set<String>> matchDimensionsMap, String groupBy, Long startTimestamp, Long endTimestamp) {
        MonitorChartData result = new MonitorChartData();
        result.setGroupBy(groupBy);

        // 0.查询符合条件的endpoint
        List<String> completeEndpoints = getEndpoints(endpoint);
        if (CollectionUtils.isEmpty(completeEndpoints)) {
            return result;
        }

        // 1.查询有效的counters
        Map<String, List<String>> endpointCountersMap = new ConcurrentHashMap<>(completeEndpoints.size());
        CountDownLatch countDownLatch = new CountDownLatch(completeEndpoints.size());
        for (String completeEndpoint : completeEndpoints) {
            Runnable runnable = () -> {
                // 1.1.查询metric所有的counters，本地缓存
                List<String> counters = getCounters(completeEndpoint, metric);
                if (CollectionUtils.isNotEmpty(counters)) {
                    // 1.2.根据查询参数筛选counters
                    List<String> matchCounters = counters.stream().filter(counter -> {
                        Map<String, String> tagsFromCounter = FalconUtils.getTagsFromCounter(counter);
                        return tagsFromCounter.entrySet().stream().allMatch(entry -> {
                            Set<String> matchValues = matchDimensionsMap.get(entry.getKey());
                            return matchValues == null || matchValues.contains(entry.getValue());
                        });
                    }).collect(Collectors.toList());
                    endpointCountersMap.put(completeEndpoint, matchCounters);
                }
                countDownLatch.countDown();
            };
            BizExecutor.getThreadPool().execute(runnable);
        }
        try {
            countDownLatch.await(2000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            LOGGER.error("getCounters thread error", e);
            Thread.currentThread().interrupt();
        }

        // 2.查询监控数据
        List<FalconGraphData> graphDataList = FalconUtils.getGraphHistoryData(endpointCountersMap, startTimestamp, endTimestamp, "AVERAGE");

        // 3.以分组维度来聚合数据
        Map<String, List<FalconGraphData.FalconDotData>> groupGraphData = groupGraphData(groupBy, graphDataList);

        // 4.补充不同线的0值数据点
        List<Long> totalTimestamp = groupGraphData.values().stream()
                .flatMap(graphData -> graphData.stream().map(FalconGraphData.FalconDotData::getTimestamp))
                .distinct()
                .sorted(Long::compareTo)
                .collect(Collectors.toList());
        for (int i = 0; i < totalTimestamp.size(); i++) {
            Long timestamp = totalTimestamp.get(i);
            int finalIndex = i;
            groupGraphData.values().forEach(graphData -> {
                if (finalIndex > graphData.size() - 1) {
                    graphData.add(new FalconGraphData.FalconDotData(timestamp, 0D));
                } else {
                    FalconGraphData.FalconDotData dotData = graphData.get(finalIndex);
                    if (dotData.getTimestamp() > timestamp) {
                        graphData.add(finalIndex, new FalconGraphData.FalconDotData(timestamp, 0D));
                    }
                }
            });
        }

        List<MonitorLineData> lineDataList = groupGraphData.entrySet()
                .stream()
                .map(entry -> {
                    List<FalconGraphData.FalconDotData> value = entry.getValue();
                    List<MonitorDotData> dots = value.stream().map(d ->
                            new MonitorDotData(d.getTimestamp(), d.getValue())).collect(Collectors.toList());

                    MonitorLineData monitorLineData = new MonitorLineData();
                    monitorLineData.setTitle(entry.getKey());
                    monitorLineData.setDots(dots);
                    return monitorLineData;
                }).collect(Collectors.toList());

        result.setLineDataList(lineDataList);

        return result;
    }

    @Override
    public Map<String, Set<String>> getCustomMonitorDimensions(String endpoint, String metric) {
        List<String> completeEndpoints = getEndpoints(endpoint);
        if (CollectionUtils.isEmpty(completeEndpoints)) {
            return Collections.emptyMap();
        }

        List<String> counters = getCountersWithoutCache(completeEndpoints, metric);
        if (CollectionUtils.isEmpty(counters)) {
            return Collections.emptyMap();
        }

        // counters中所有的tags作一个聚合
        Map<String, Set<String>> result = new HashMap<>(counters.size());
        for (String counter : counters) {
            Map<String, String> tagsFromCounter = FalconUtils.getTagsFromCounter(counter);
            for (Map.Entry<String, String> entry : tagsFromCounter.entrySet()) {
                Set<String> tagValues = result.get(entry.getKey());
                if (tagValues == null) {
                    tagValues = Sets.newHashSet(entry.getValue());
                    result.put(entry.getKey(), tagValues);
                } else {
                    tagValues.add(entry.getValue());
                }
            }
        }

        return result;
    }

    /**
     * 分组聚合出图线数据
     * @param groupByDimension 分组维度，例如channelId
     * @param graphDataList 所有的点
     * @return key是分组的值，例如1、70001，为一条线；value是线上的所有点数据，保持有序
     */
    private Map<String, List<FalconGraphData.FalconDotData>> groupGraphData(String groupByDimension, List<FalconGraphData> graphDataList) {
        Transaction transaction = Cat.newTransaction("Business.Monitor", "groupGraphData");
        Map<String, List<FalconGraphData.FalconDotData>> groupGraphData = new HashMap<>();
        for (FalconGraphData graphData : graphDataList) {
            String dataCounter = graphData.getCounter();
            Map<String, String> dataTags = Collections.emptyMap();
            try {
                dataTags = FalconUtils.getTagsFromCounter(dataCounter);
            } catch (IllegalArgumentException e) {
                LOGGER.error("getTagsFromCounter failed, counter: {}", dataCounter, e);
            }

            Optional<Map.Entry<String, String>> optional = dataTags.entrySet()
                    .stream()
                    .filter(entry -> entry.getKey().equals(groupByDimension))
                    .findFirst();
            if (optional.isPresent()) {
                String dataTagValue = optional.get().getValue();
                List<FalconGraphData.FalconDotData> totalGraphDataInCurrentTag = groupGraphData.get(dataTagValue);
                if (totalGraphDataInCurrentTag == null) {
                    totalGraphDataInCurrentTag = graphData.getValues();
                    groupGraphData.put(dataTagValue, totalGraphDataInCurrentTag);
                } else {
                    groupGraphData.put(dataTagValue, mergeGraph(graphData.getValues(), totalGraphDataInCurrentTag));
                }
            } else {
                List<FalconGraphData.FalconDotData> unknownTagGraphData = groupGraphData.get("ALL");
                if (unknownTagGraphData == null) {
                    unknownTagGraphData = graphData.getValues();
                    groupGraphData.put("ALL", unknownTagGraphData);
                } else {
                    groupGraphData.put("ALL", mergeGraph(graphData.getValues(), unknownTagGraphData));
                }
            }
        }
        transaction.setSuccessStatus();
        transaction.complete();
        return groupGraphData;
    }

    /**
     * 两个列表必须有序，返回有序列表
     * @param graph1
     * @param graph2
     */
    private List<FalconGraphData.FalconDotData> mergeGraph(List<FalconGraphData.FalconDotData> graph1, List<FalconGraphData.FalconDotData> graph2) {
        boolean graph1IsEmpty = CollectionUtils.isEmpty(graph1);
        boolean graph2IsEmpty = CollectionUtils.isEmpty(graph2);
        if (graph1IsEmpty && graph2IsEmpty) {
            return Collections.emptyList();
        }
        if (graph1IsEmpty) {
            return graph2;
        }
        if (graph2IsEmpty) {
            return graph1;
        }
        List<FalconGraphData.FalconDotData> finalGraphData = Lists.newArrayListWithCapacity(graph1.size() + graph2.size());
        int graph1Index = 0;
        int graph2Index = 0;
        while (graph1Index < graph1.size() && graph2Index < graph2.size()) {
            FalconGraphData.FalconDotData graph1DotData = graph1.get(graph1Index);
            FalconGraphData.FalconDotData graph2DotData = graph2.get(graph2Index);
            if (graph1DotData.getTimestamp() < graph2DotData.getTimestamp()) {
                finalGraphData.add(graph1DotData);
                graph1Index++;
            } else if (graph1DotData.getTimestamp() > graph2DotData.getTimestamp()) {
                finalGraphData.add(graph2DotData);
                graph2Index++;
            } else {
                finalGraphData.add(new FalconGraphData.FalconDotData(graph1DotData.getTimestamp(), new BigDecimal(graph1DotData.getValue()).add(new BigDecimal(graph2DotData.getValue())).doubleValue()));
                graph1Index++;
                graph2Index++;
            }
        }
        if (graph1Index < graph1.size()) {
            finalGraphData.addAll(graph1.subList(graph1Index, graph1.size()));
        } else if (graph2Index < graph2.size()) {
            finalGraphData.addAll(graph2.subList(graph2Index, graph2.size()));
        }
        return finalGraphData;
    }

    /**
     * 获取endpoint
     * @param falconEndpoint
     * @return
     */
    private List<String> getEndpoints(String falconEndpoint) {
        return FalconUtils.getEndpoints(falconEndpoint, MAX_POINTERS_LIMIT);
    }

    /**
     * 获取endpoint下的counter
     * @param endpoint
     * @param metric
     * @return
     */
    private List<String> getCounters(String endpoint, String metric) {
        Transaction getCountersTransaction = Cat.newTransaction("Business.Monitor", "getCounters");
        Pair<String, String> key = new ImmutablePair<>(endpoint, metric);
        try {
            List<String> counters = countersInEndpointCache.get(key);
            getCountersTransaction.setSuccessStatus();
            return counters;
        } catch (ExecutionException e) {
            LOGGER.error("countersInEndpointCache get failed. key: {}", key, e);
        } finally {
            getCountersTransaction.complete();
        }
        return Collections.emptyList();
    }

    /**
     * 获取endpoints下的counter
     * @param endpoints
     * @param metric
     * @return
     */
    private List<String> getCountersWithoutCache(List<String> endpoints, String metric) {
        return FalconUtils.getCounters(endpoints, metric, MAX_COUNTERS_LIMIT);
    }
}
