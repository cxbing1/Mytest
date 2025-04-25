package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskTag;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.ContinuousRecordType;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import lombok.Data;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 应用中的任务
 */
@Data
public class AppTask implements Serializable {

    private static final long serialVersionUID = -3980559188258827605L;

    /**
     * ID
     */
    private int id;

    /**
     * 任务实例ID
     */
    private Integer instanceTaskId;

    /**
     * 任务唯一ID，由业务进行配置
     */
    private String gid;

    /**
     *  任务名称
     */
    private String name;

    /**
     * 上线状态，null或TaskStatusEnum.NOT_SET都是从未设置过的，默认使用APP的状态
     */
    private TaskStatusEnum onlineStatus;

    /**
     * 任务开始时间
     */
    private Date startTime;

    /**
     * 任务结束时间
     */
    private Date endTime;

    /**
     * 用户是否自动领取，false：用户需要手动领取，true：用户无需手动领取
     */
    private Boolean autoStart;

    /**
     * 用户进度的回滚类型
     */
    private TaskRollbackTypeEnum rollbackType;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题
     */
    private String subTitle;

    /**
     * 图片链接
     */
    private String imageUrl;

    /**
     * 跳转文案
     */
    private String redirectDesc;

    /**
     * 跳转链接
     */
    private String redirectUrl;

    /**
     * 重复完成周期类型
     */
    private TaskPeriodTypeEnum repeatablePeriodType;

    /**
     * 自定义重复周期长度，仅repeatablePeriodType=CUSTOM
     */
    private Long repeatablePeriod;

    /**
     * 自定义重复周期长度的单位
     */
    private RepeatedPeriodUnitEnum repeatablePeriodUnit;

    /**
     * 单周期内可重复完成的次数
     */
    private Integer repeatableCountInPeriod;

    /**
     * 可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限
     */
    private Integer repeatableTotalCount;

    /**
     * 组合类型
     * 0：无序
     * 1：有序
     * 2：任一
     */
    private TaskConditionComposeTypeEnum composeType;

    /**
     * 进度值类型
     */
    private ConditionProgressTypeEnum progressType;

    /**
     * 连续记录类型
     * 仅progressType=CONTINUOUS
     */
    private ContinuousRecordType continuousRecordType;

    /**
     * 条件列表，组合形式由composeType确定
     */
    private List<AppTaskCondition> conditionList;

    /**
     * 奖励配置列表
     */
    private List<AppTaskReward> rewardList;

    /**
     * 通知配置列表
     */
    private List<TaskNotice> noticeList;

    /**
     * 标签列表
     */
    private List<TaskTag> tagList;

    /**
     * 业务自定义参数
     */
    private String customParam;

    /**
     * AB测试
     */
    private AbTest abTest;

    /**
     * 创建时间
     */
    private Date created;

    /**
     * 更新时间
     */
    private Date updated;

    private static void scanFields(Object obj, int deep) throws IllegalAccessException, InstantiationException {
        Class tClass = obj.getClass();
        Field[] fields = tClass.getDeclaredFields();
        for (int i = 0, fieldsLength = fields.length; i < fieldsLength; i++) {
            Field f = fields[i];
            if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            //System.out.printf("%s%2d 属性名：%-25s\t属性值：%s\t字段类型：%s\n", Strings.repeat(' ', deep), i, f.getName(), f.get(obj), f.getGenericType());

            Class<?> fClass = f.getType();
            String fTypeName = fClass.getName();
            if ("java.lang.String".equals(fTypeName)) {
                // replace below this line if needed
                f.set(obj, "{{ooo}}");
            } else if (f.getType().isEnum()) {
                continue;
            } else if (fTypeName.startsWith("com.maoyan.movie.taskcenter.domain")) {
                if (f.get(obj) == null) {
                    Object newValue = f.getType().newInstance();
                    f.set(obj, newValue);
                }
                scanFields(f.get(obj), deep + 1);
            } else if (List.class.isAssignableFrom(fClass)) {
                List list = (List)f.get(obj);
                if (list == null) {
                    continue;
                }
                for (Object e : list) {
                    scanFields(e, deep + 1);
                }

            } else if (Map.class.isAssignableFrom(fClass)) {
                Map map = (Map)f.get(obj);
                if (map == null) {
                    continue;
                }
                for (Object value : map.values()) {
                    scanFields(value, deep + 1);
                }
            }
        }
    }

}
