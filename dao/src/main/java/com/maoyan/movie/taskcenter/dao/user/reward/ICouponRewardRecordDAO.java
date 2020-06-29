package com.maoyan.movie.taskcenter.dao.user.reward;

import com.dianping.zebra.dao.datasource.ZebraRouting;
import com.maoyan.movie.taskcenter.domain.user.reward.po.UserCouponRewardPO;
import org.apache.ibatis.annotations.*;

@ZebraRouting("userProgressDataSource")
public interface ICouponRewardRecordDAO {

    @Insert({"INSERT INTO user_reward_coupon",
            "(user_id, channel_id, coupon_project_id, coupon_project_status, risk_coupon_project_id, risk_coupon_project_status)",
            "VALUES(",
            "#{userId}, #{channelId}, #{couponProjectId}, #{couponProjectStatus}, #{riskCouponProjectId}, #{riskCouponProjectStatus}",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(UserCouponRewardPO userCouponRewardPO);

    @Update({"UPDATE user_reward_coupon SET ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "coupon_project_id = #{couponProjectId}, ",
            "coupon_project_status = #{couponProjectStatus}, ",
            "risk_coupon_project_id = #{riskCouponProjectId}, ",
            "risk_coupon_project_status = #{riskCouponProjectStatus} ",
            "WHERE id = #{id} AND user_id = #{userId}"})
    int update(UserCouponRewardPO userCouponRewardPO);

    @Update("UPDATE user_reward_coupon SET deleted = 1 WHERE id = #{id} AND user_id = #{userId}")
    void delete(UserCouponRewardPO userCouponRewardPO);

    @Select("SELECT * FROM user_reward_coupon WHERE deleted = 0 AND id = #{id} AND user_id = #{userId}")
    UserCouponRewardPO getById(@Param("id") int id, @Param("userId") long userId);
}
