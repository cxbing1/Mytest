package com.maoyan.movie.taskcenter.dao.user.reward;

import com.maoyan.movie.taskcenter.domain.user.reward.po.UserRewardPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface IRewardRecordDAO {

    @Insert({"INSERT INTO user_reward",
            "(task_id, task_progress_id, user_id, channel_id, reward_type, type_reward_id, deliver_status, deliver_time)",
            "VALUES(",
            "#{taskId}, #{taskProgressId}, #{userId}, #{channelId}, #{rewardType}, #{typeRewardId}, #{deliverStatus}, #{deliverTime}",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(UserRewardPO userRewardPO);

    @Update({"UPDATE user_reward SET ",
            "task_id = #{taskId}, ",
            "task_progress_id = #{taskProgressId}, ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "reward_type = #{rewardType}, ",
            "type_reward_id = #{typeRewardId}, ",
            "deliver_status = #{deliverStatus} ",
            "deliver_time = #{deliverTime} ",
            "WHERE id = #{id} AND user_id = #{userId}"})
    int update(UserRewardPO userRewardPO);

    @Delete("DELETE FROM user_task_condition_progress WHERE id = #{id} AND user_id = #{userId}")
    void delete(UserRewardPO userRewardPO);

    @Select("SELECT * FROM user_reward WHERE id = #{id} AND user_id = #{userId}")
    UserRewardPO getById(@Param("id") long id, @Param("userId") long userId);

    @Select("SELECT id FROM user_reward WHERE user_id = #{userId} AND task_id = #{taskId} AND task_progress_id = #{taskProgressId}")
    List<Integer> getIdByTaskProgress(@Param("userId") long userId, @Param("taskId") int taskId, @Param("taskProgressId") long taskProgressId);
}
