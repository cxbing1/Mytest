package com.maoyan.movie.taskcenter.dao.user.reward;

import com.maoyan.movie.taskcenter.domain.user.reward.po.UserCouponRewardPO;
import org.apache.ibatis.annotations.*;

public interface ICouponRewardRecordDAO {

    @Insert({"INSERT INTO user_reward_coupon",
            "(user_id, channel_id, coupon_project_id, coupon_project_status, risk_coupon_project_id, risk_coupon_project_status)",
            "VALUES(",
            "#{userId}, #{channelId}, #{couponProjectId}, #{couponProjectStatus}, #{riskCouponProjectId}, #{riskCouponProjectStatus}",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(UserCouponRewardPO userCouponRewardPO);

    @Update({"UPDATE user_reward_coupon SET ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "coupon_project_id = #{couponProjectId}, ",
            "coupon_project_status = #{couponProjectStatus}, ",
            "risk_coupon_project_id = #{riskCouponProjectId}, ",
            "risk_coupon_project_status = #{riskCouponProjectStatus} ",
            "WHERE id = #{id}"})
    int update(UserCouponRewardPO userCouponRewardPO);

    @Update("UPDATE user_reward_coupon SET deleted = 1 WHERE id = #{id}")
    void delete(UserCouponRewardPO userCouponRewardPO);

    @Select("SELECT * FROM user_reward_coupon WHERE deleted = 0 AND id = #{id}")
    UserCouponRewardPO getById(@Param("id") int id);
}
