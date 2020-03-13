package com.maoyan.movie.taskcenter.provider.utils.web;

public class Paging {
    private int offset;
    private int limit;
    private int total;
    private boolean hasMore;
    private Long timestamp;

    public Paging() {
    }

    public Paging(int offset, int limit, int total, boolean hasMore) {
        this.offset = offset;
        this.limit = limit;
        this.total = total;
        this.hasMore = hasMore;
    }

    public Paging(int offset, int limit, int total, boolean hasMore, Long timestamp) {
        this.offset = offset;
        this.limit = limit;
        this.total = total;
        this.hasMore = hasMore;
        this.timestamp = timestamp;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public boolean isHasMore() {
        return hasMore;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "Paging{" +
                "offset=" + offset +
                ", limit=" + limit +
                ", total=" + total +
                ", hasMore=" + hasMore +
                ", timestamp=" + timestamp +
                '}';
    }
}
