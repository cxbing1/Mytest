package com.maoyan.movie.taskcenter.service.user.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.common.util.EncodeUtils;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.IUserRecordDAO;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.UserRecordPO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import com.maoyan.movie.taskcenter.service.user.IUserConditionRecordRepository;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author yangying14
 * @since 2020-07-23
 */
@Service("userConditionRecordRepository")
public class UserConditionRecordRepositoryImpl implements IUserConditionRecordRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserConditionRecordRepositoryImpl.class);

    private static final TypeReference<Map<String, String>> MAP_STRING_STRING_TYPE = new TypeReference<Map<String, String>>() {};

    @Resource
    private IUserRecordDAO userEventDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 用户记录ID+用户ID -> 用户记录
    private ISquirrelTransactionBindingCacheService.Fn<Pair<Integer, Long>, UserRecord> userRecordCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Pair<Integer, Long>, UserRecord>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Pair<Integer, Long> idUserId) {
            return String.format("user:record:%d_%d", idUserId.getLeft(), idUserId.getRight());
        }

        @Override
        public UserRecord get(Pair<Integer, Long> idUserId) {
            return getFromDB(idUserId.getLeft(), idUserId.getRight());
        }

        @Override
        public int timeOut() {
            return 15 * MinuteUnit;
        }
    };

    @Override
    public UserRecord newUserRecord(int taskId, int conditionId, UserEvent userEvent, String idempotentKey) {
        return new UserRecord(userEvent.getUserId(), userEvent.getChannelId(), taskId, conditionId,
                TaskConditionTypeEnum.EVENT, generateEventRecordUniqueKey(userEvent),
                userEvent,
                0, 0,
                userEvent.getValueCount(), new Date(userEvent.getTimestamp()), new Date(userEvent.getEventTime()), idempotentKey, null);
    }

    @Override
    public UserRecord newUserRecord(int taskId, int conditionId,
                                    long userId, int channelId,
                                    int subTaskId, long subTaskProgressId,
                                    Date timestamp, Date eventTime,
                                    long valueCount, Map<String, String> sourceExtInfo) {
        return new UserRecord(userId, channelId, taskId, conditionId,
                TaskConditionTypeEnum.SUB_TASK, generateSubTaskRecordUniqueKey(subTaskProgressId),
                null,
                subTaskId, subTaskProgressId,
                valueCount, timestamp, eventTime, generateSubTaskRecordUniqueKey(subTaskProgressId), sourceExtInfo);
    }

    private String generateEventRecordUniqueKey(UserEvent userEvent) {
        return String.format("%d:%s", userEvent.getEventId(), userEvent.getBizId());
    }

    private String generateSubTaskRecordUniqueKey(long subTaskProgressId) {
        return String.format("0:%d", subTaskProgressId);
    }

    @Override
    public void add(UserRecord userRecord) {
        validate(userRecord);
        UserRecordPO po = transformToPO(userRecord);
        userEventDAO.add(po);
        userRecord.setId(po.getId());
    }

    @Override
    @Transactional
    public void remove(List<UserRecord> userEventList) {
        if (userEventList == null) {
            return;
        }
        userEventList.forEach(e -> {
            userEventDAO.delete(e.getId(), e.getUserId());
            squirrelTransactionBindingCacheService.evict(Pair.of(e.getId(), e.getUserId()), userRecordCacheFn);
        });
    }

    @Override
    public List<UserRecord> getUserRecordListInTimeRange(long userId, int taskId, int conditionId, Date beginTime, Date endTime) {
        List<UserRecordPO> poList = userEventDAO.getUserRecordListInTimeRange(userId, taskId, conditionId, beginTime, endTime);
        if (poList == null) {
            return null;
        }
        return poList.stream().map(this::transformFromPO).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public UserRecord getUserRecord(long userId, int taskId, int conditionId, String uniqueKey) {
        int uniqueKeyCrc32 = EncodeUtils.getCrc32(uniqueKey);
        UserRecordPO po = userEventDAO.getUserRecord(userId, taskId, conditionId, uniqueKey, uniqueKeyCrc32);
        if (po == null) {
            return null;
        }
        return transformFromPO(po);
    }

    @Override
    public UserRecord getIdempotentUserRecord(long userId, int taskId, int conditionId, String idempotentKey) {
        int idempotentKeyCrc32 = EncodeUtils.getCrc32(idempotentKey);
        UserRecordPO po = userEventDAO.getIdempotentUserRecord(userId, taskId, conditionId, idempotentKey, idempotentKeyCrc32);
        if (po == null) {
            return null;
        }
        return transformFromPO(po);
    }

    @Override
    public boolean isUserRecordExisted(long userId, int taskId, int conditionId, String uniqueKey) {
        int uniqueKeyCrc32 = EncodeUtils.getCrc32(uniqueKey);
        Integer userRecordId = userEventDAO.getUserRecordId(userId, taskId, conditionId, uniqueKey, uniqueKeyCrc32);
        return userRecordId != null && userRecordId > 0;
    }

    @Override
    public boolean isUserRecordExistedByIdempotentKey(long userId, int taskId, int conditionId, String idempotentKey) {
        int idempotentKeyCrc32 = EncodeUtils.getCrc32(idempotentKey);
        Integer userRecordId = userEventDAO.getUserRecordIdByIdempotentKey(userId, taskId, conditionId, idempotentKey, idempotentKeyCrc32);
        return userRecordId != null && userRecordId > 0;
    }

    @Override
    public List<UserRecord> getUserRecord(long userId) {
        List<UserRecordPO> poList = userEventDAO.getUserAllRecord(userId);
        if (poList == null) {
            return null;
        }
        return poList.stream().map(this::transformFromPO).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public void updateUser(UserRecord sourceUserRecord, long destUserId) {
        UserRecord destUserRecord = new UserRecord(destUserId, sourceUserRecord.getChannelId(), sourceUserRecord.getTaskId(),
                sourceUserRecord.getConditionId(), sourceUserRecord.getRecordType(),
                sourceUserRecord.getUniqueKey(), sourceUserRecord.getEventDetail(),
                sourceUserRecord.getSubTaskId(), sourceUserRecord.getSubTaskProgressId(),
                sourceUserRecord.getValueCount(), sourceUserRecord.getTimestamp(),
                sourceUserRecord.getEventTime(), sourceUserRecord.getIdempotentKey(),
                sourceUserRecord.getSourceExtInfo());
        boolean isRecordExisted = isUserRecordExisted(destUserRecord.getUserId(),
                destUserRecord.getTaskId(), destUserRecord.getConditionId(), destUserRecord.getUniqueKey());
        if (!isRecordExisted) {
            add(destUserRecord);
        }
        remove(Lists.newArrayList(sourceUserRecord));
    }

    private void validate(UserRecord userRecord) {
        Preconditions.checkArgument(userRecord != null, "userRecord cannot be null");
        Preconditions.checkArgument(userRecord.getUserId() > 0, "userRecord userId must be positive");
        Preconditions.checkArgument(userRecord.getTaskId() > 0, "userRecord taskId must be positive: " + userRecord.getTaskId());
        Preconditions.checkArgument(userRecord.getConditionId() > 0, "userRecord conditionId must be positive: " + userRecord.getConditionId());

        if (userRecord.getRecordType() == TaskConditionTypeEnum.EVENT) {
            Preconditions.checkArgument(userRecord.getEventDetail() != null, "userRecord eventDetail cannot be null");
        } else if (userRecord.getRecordType() == TaskConditionTypeEnum.SUB_TASK) {
            Preconditions.checkArgument(userRecord.getSubTaskId() > 0 && userRecord.getSubTaskProgressId() > 0,
                    "userRecord subTaskId %d and subTaskProgressId %d must be positive", userRecord.getSubTaskId(), userRecord.getSubTaskProgressId());
        } else {
            Preconditions.checkArgument(false, "invalid recordType: " + userRecord.getRecordType());
        }

        Preconditions.checkArgument(userRecord.getValueCount() > 0, "userRecord valueCount must be positive");
        Preconditions.checkArgument(userRecord.getTimestamp() != null && userRecord.getTimestamp().getTime() > 0, "userRecord timestamp must be positive");
        Preconditions.checkArgument(userRecord.getEventTime() != null && userRecord.getEventTime().getTime() > 0, "userRecord eventTime must be positive");
    }

    private UserRecord getFromDB(int id, long userId) {
        UserRecordPO po = userEventDAO.getById(id, userId);
        if (po == null) {
            return null;
        }
        return transformFromPO(po);
    }
    private UserRecord transformFromPO(UserRecordPO po) {
        if (po == null) {
            return null;
        }
        UserRecord userRecord = new UserRecord();
        userRecord.setId(po.getId());
        userRecord.setUserId(po.getUserId());
        userRecord.setChannelId(po.getChannelId());
        userRecord.setTaskId(po.getTaskId());
        userRecord.setConditionId(po.getConditionId());
        userRecord.setRecordType(TaskConditionTypeEnum.getByCode(po.getRecordType()));
        userRecord.setUniqueKey(po.getUniqueKey());
        if (userRecord.getRecordType() == TaskConditionTypeEnum.EVENT) {
            userRecord.setEventDetail(JSON.parseObject(po.getEventDetail(), UserEvent.class));
            userRecord.setSourceExtInfo(userRecord.getEventDetail().getExtInfo());
            userRecord.setValueCount(po.getValueCount());
        } else if (userRecord.getRecordType() == TaskConditionTypeEnum.SUB_TASK) {
            userRecord.setSubTaskId(po.getSubTaskId());
            userRecord.setSubTaskProgressId(po.getSubTaskProgressId());
            if (StringUtils.isNotBlank(po.getSourceExtInfo())) {
                userRecord.setSourceExtInfo(JSON.parseObject(po.getSourceExtInfo(), MAP_STRING_STRING_TYPE));
            } else {
                userRecord.setSourceExtInfo(Collections.emptyMap());
            }
            userRecord.setValueCount(po.getValueCount());
        }
        userRecord.setIdempotentKey(po.getIdempotentKey());
        userRecord.setTimestamp(po.getTimestamp());
        userRecord.setEventTime(po.getEventTime());
        userRecord.setCreated(po.getCreated());
        userRecord.setUpdated(po.getUpdated());
        return userRecord;
    }

    private UserRecordPO transformToPO(UserRecord userRecord) {
        if (userRecord == null) {
            return null;
        }
        UserRecordPO po = new UserRecordPO();
        po.setId(userRecord.getId());
        po.setUserId(userRecord.getUserId());
        po.setChannelId(userRecord.getChannelId());
        po.setTaskId(userRecord.getTaskId());
        po.setConditionId(userRecord.getConditionId());
        po.setRecordType(userRecord.getRecordType().getCode());
        po.setUniqueKey(userRecord.getUniqueKey());
        po.setUniqueKeyCrc32(EncodeUtils.getCrc32(userRecord.getUniqueKey()));
        if (userRecord.getRecordType() == TaskConditionTypeEnum.EVENT) {
            po.setEventDetail(JSON.toJSONString(userRecord.getEventDetail()));
            po.setSourceExtInfo(StringUtils.EMPTY);
        } else if (userRecord.getRecordType() == TaskConditionTypeEnum.SUB_TASK) {
            po.setSubTaskId(userRecord.getSubTaskId());
            po.setSubTaskProgressId(userRecord.getSubTaskProgressId());
            if (userRecord.getSourceExtInfo() != null && !userRecord.getSourceExtInfo().isEmpty()) {
                po.setSourceExtInfo(JSON.toJSONString(userRecord.getSourceExtInfo()));
            } else {
                po.setSourceExtInfo(StringUtils.EMPTY);
            }
        }
        po.setValueCount(userRecord.getValueCount());
        po.setIdempotentKey(userRecord.getIdempotentKey());
        po.setIdempotentKeyCrc32(EncodeUtils.getCrc32(userRecord.getIdempotentKey()));
        po.setTimestamp(userRecord.getTimestamp());
        po.setEventTime(userRecord.getEventTime());
        return po;
    }
}
