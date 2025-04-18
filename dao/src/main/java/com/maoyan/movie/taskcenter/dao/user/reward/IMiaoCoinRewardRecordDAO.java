package com.maoyan.movie.taskcenter.dao.user.reward;

import com.maoyan.movie.taskcenter.domain.user.reward.po.UserMiaoCoinRewardPO;
import org.apache.ibatis.annotations.*;

public interface IMiaoCoinRewardRecordDAO {

    @Insert({"INSERT INTO user_reward_miao_coin",
            "(send_id, user_id, channel_id, send_status, final_num, expect_num, before_num_daily)",
            "VALUES(",
            "#{sendId}, #{userId}, #{channelId}, #{sendStatus}, #{finalNum}, #{expectNum}, #{beforeNumDaily}",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(UserMiaoCoinRewardPO userMiaoCoinRewardPO);

    @Update({"UPDATE user_reward_miao_coin SET ",
            "send_id = #{sendId}, ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "send_status = #{sendStatus}, ",
            "final_num = #{finalNum}, ",
            "expect_num = #{expectNum}, ",
            "before_num_daily = #{beforeNumDaily} ",
            "WHERE id = #{id} AND user_id = #{userId}"})
    int update(UserMiaoCoinRewardPO userMiaoCoinRewardPO);

    @Delete("DELETE FROM user_reward_miao_coin WHERE id = #{id} AND user_id = #{userId}")
    void delete(UserMiaoCoinRewardPO userMiaoCoinRewardPO);

    @Select("SELECT * FROM user_reward_miao_coin WHERE id = #{id} AND user_id = #{userId}")
    UserMiaoCoinRewardPO getById(@Param("id") int id, @Param("userId") long userId);
}
