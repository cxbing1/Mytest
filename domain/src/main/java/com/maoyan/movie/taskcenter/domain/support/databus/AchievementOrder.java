package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * @author xurongyang<xurongyang@meituan.com>
 **/
public class AchievementOrder {

    //从databus同步过来的id为OrderId
    @JSONField(name = "id")
    private long id;

    private long orderId;

    @JSONField(name = "user_id")
    private long userId;

    @JSONField(name = "dp_user_id")
    private long dpUserId;

    @JSONField(name = "cinema_id")
    private int cinemaId;

    @JSONField(name = "movie_id")
    private int movieId;

    @JSONField(name = "show_id")
    private int showId;

    @JSONField(name = "show_time")
    private Date showTime;

    @JSONField(name = "order_time")
    private Date orderTime;

    @JSONField(name = "total_money")
    private float totalMoney;

    @JSONField(name = "ticket_type")
    private int ticketType;

    @JSONField(name = "refund_status")
    private int refundStatus;

    @JSONField(name = "fix_status")
    private int fixStatus;

    @JSONField(name = "exchange_status")
    private int exchangeStatus;

    @JSONField(name = "status")
    private int status;

    @JSONField(name = "modified")
    private Date orderModified;

    @JSONField(name = "seat_num")
    private int seatNum;

    @JSONField(name = "info_j")
    private OrderExtInfo orderExtInfo;

    private Date showEndTime;

    private Date created;

    private Date updated;

    @JSONField(name = "pay_money")
    private double payMoney;

    @JSONField(name = "pay_status")
    private int payStatus;

    public int getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(int payStatus) {
        this.payStatus = payStatus;
    }

    public double getPayMoney() {
        return payMoney;
    }

    public void setPayMoney(double payMoney) {
        this.payMoney = payMoney;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getDpUserId() {
        return dpUserId;
    }

    public void setDpUserId(long dpUserId) {
        this.dpUserId = dpUserId;
    }

    public long getOrderId() {
        return orderId;
    }

    public void setOrderId(long orderId) {
        this.orderId = orderId;
    }

    public int getCinemaId() {
        return cinemaId;
    }

    public void setCinemaId(int cinemaId) {
        this.cinemaId = cinemaId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getShowId() {
        return showId;
    }

    public void setShowId(int showId) {
        this.showId = showId;
    }

    public Date getShowTime() {
        return showTime;
    }

    public void setShowTime(Date showTime) {
        this.showTime = showTime;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public float getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(float totalMoney) {
        this.totalMoney = totalMoney;
    }

    public int getTicketType() {
        return ticketType;
    }

    public void setTicketType(int ticketType) {
        this.ticketType = ticketType;
    }

    public int getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(int refundStatus) {
        this.refundStatus = refundStatus;
    }

    public int getFixStatus() {
        return fixStatus;
    }

    public void setFixStatus(int fixStatus) {
        this.fixStatus = fixStatus;
    }

    public int getExchangeStatus() {
        return exchangeStatus;
    }

    public void setExchangeStatus(int exchangeStatus) {
        this.exchangeStatus = exchangeStatus;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Date getOrderModified() {
        return orderModified;
    }

    public void setOrderModified(Date orderModified) {
        this.orderModified = orderModified;
    }

    public int getSeatNum() {
        return seatNum;
    }

    public void setSeatNum(int seatNum) {
        this.seatNum = seatNum;
    }

    public OrderExtInfo getOrderExtInfo() {
        return orderExtInfo;
    }

    public void setOrderExtInfo(OrderExtInfo orderExtInfo) {
        this.orderExtInfo = orderExtInfo;
    }

    public Date getShowEndTime() {
        return showEndTime;
    }

    public void setShowEndTime(Date showEndTime) {
        this.showEndTime = showEndTime;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }

    @Override
    public String toString() {
        return "AchievementOrder{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", userId=" + userId +
                ", cinemaId=" + cinemaId +
                ", movieId=" + movieId +
                ", showId=" + showId +
                ", showTime=" + showTime +
                ", orderTime=" + orderTime +
                ", totalMoney=" + totalMoney +
                ", ticketType=" + ticketType +
                ", refundStatus=" + refundStatus +
                ", fixStatus=" + fixStatus +
                ", status=" + status +
                ", orderModified=" + orderModified +
                ", seatNum=" + seatNum +
                ", orderExtInfo=" + orderExtInfo +
                ", showEndTime=" + showEndTime +
                ", created=" + created +
                ", updated=" + updated +
                ", payMoney=" + payMoney +
                '}';
    }
}
