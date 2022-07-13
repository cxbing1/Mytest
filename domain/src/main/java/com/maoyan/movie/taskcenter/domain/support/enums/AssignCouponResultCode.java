package com.maoyan.movie.taskcenter.domain.support.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 发券接口的code枚举
 */
public enum AssignCouponResultCode {
    CODE_USER_CAN_GET(0, "可以领取"),

    CODE_ACTIVITY_OVER(1, "活动结束"),

    CODE_GAIN_USER_INFO_FAILED(2, "用户信息获取失败"),

    CODE_USER_HAD_GOTTEN(3, "用户已领取"),

    CODE_USER_GOTTEN_FAILED(4, "领券失败"),

    CODE_ASSIGN_COUPON_SECCESS(5, "发券成功"),

    CODE_SERVE_ERROR(6, "服务错误"),

    CODE_COUPON_UNDERSTOCK(7, "库存不足"),

    CODE_PARAMETER_ERROR(8, "参数错误"),

    CODE_USER_SO_MANY(40000, "领取人数过多，请稍后尝试"),

    CODE_PART_CHEATED(50000, "方案发券部分风控");

    int code;
    String desc;

    public static final Map<Integer, AssignCouponResultCode> map = new HashMap<Integer, AssignCouponResultCode>();

    static {
        map.put(0, CODE_USER_CAN_GET);
        map.put(1, CODE_ACTIVITY_OVER);
        map.put(2, CODE_GAIN_USER_INFO_FAILED);
        map.put(3, CODE_USER_HAD_GOTTEN);
        map.put(4, CODE_USER_GOTTEN_FAILED);
        map.put(5, CODE_ASSIGN_COUPON_SECCESS);
        map.put(6, CODE_SERVE_ERROR);
        map.put(7, CODE_COUPON_UNDERSTOCK);
        map.put(8, CODE_PARAMETER_ERROR);
        map.put(40000, CODE_USER_SO_MANY);
        map.put(50000, CODE_PART_CHEATED);
    }

    AssignCouponResultCode(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
