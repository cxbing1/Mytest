package com.maoyan.movie.taskcenter.domain.support;

import com.maoyan.movie.taskcenter.domain.support.enums.AssignCouponResultCode;
import com.meituan.service.mobile.movie.thrift.marketing.TCouponInfo;
import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2020/1/6 上午11:40
 * @Email wuwenliang02@maoyan.com
 */
public class AssignProjectResultDO {

    private AssignCouponResultCode resultCode;

    private List<TCouponInfo> couponInfoList;

    public AssignCouponResultCode getResultCode() {
        return resultCode;
    }

    public void setResultCode(AssignCouponResultCode resultCode) {
        this.resultCode = resultCode;
    }

    public List<TCouponInfo> getCouponInfoList() {
        return couponInfoList;
    }

    public void setCouponInfoList(List<TCouponInfo> couponInfoList) {
        this.couponInfoList = couponInfoList;
    }
}
