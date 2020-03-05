package com.maoyan.movie.taskcenter.domain.support.web;

import java.beans.ConstructorProperties;

/**
 * @Author wuwenliang
 * @Date 2019/7/17 下午8:08
 * @Email wuwenliang02@maoyan.com
 */
public class Paging {
    private int offset;
    private int limit;
    private int total;
    private boolean hasMore;

    public static Paging.PagingBuilder builder() {
        return new Paging.PagingBuilder();
    }

    public int getOffset() {
        return this.offset;
    }

    public int getLimit() {
        return this.limit;
    }

    public int getTotal() {
        return this.total;
    }

    public boolean isHasMore() {
        return this.hasMore;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public void setHasMore(boolean hasMore) {
        this.hasMore = hasMore;
    }

    @Override
    public boolean equals(Object o) {
        if(o == this) {
            return true;
        } else if(!(o instanceof Paging)) {
            return false;
        } else {
            Paging other = (Paging)o;
            return !other.canEqual(this)?false:(this.getOffset() != other.getOffset()?false:(this.getLimit() != other.getLimit()?false:(this.getTotal() != other.getTotal()?false:this.isHasMore() == other.isHasMore())));
        }
    }

    protected boolean canEqual(Object other) {
        return other instanceof Paging;
    }

    @Override
    public int hashCode() {
        boolean PRIME = true;
        byte result = 1;
        int result1 = result * 59 + this.getOffset();
        result1 = result1 * 59 + this.getLimit();
        result1 = result1 * 59 + this.getTotal();
        result1 = result1 * 59 + (this.isHasMore()?79:97);
        return result1;
    }

    @Override
    public String toString() {
        return "Paging(offset=" + this.getOffset() + ", limit=" + this.getLimit() + ", total=" + this.getTotal() + ", hasMore=" + this.isHasMore() + ")";
    }

    public Paging() {
    }

    @ConstructorProperties({"offset", "limit", "total", "hasMore"})
    public Paging(int offset, int limit, int total, boolean hasMore) {
        this.offset = offset;
        this.limit = limit;
        this.total = total;
        this.hasMore = hasMore;
    }

    public static class PagingBuilder {
        private int offset;
        private int limit;
        private int total;
        private boolean hasMore;

        PagingBuilder() {
        }

        public Paging.PagingBuilder offset(int offset) {
            this.offset = offset;
            return this;
        }

        public Paging.PagingBuilder limit(int limit) {
            this.limit = limit;
            return this;
        }

        public Paging.PagingBuilder total(int total) {
            this.total = total;
            return this;
        }

        public Paging.PagingBuilder hasMore(boolean hasMore) {
            this.hasMore = hasMore;
            return this;
        }

        public Paging build() {
            return new Paging(this.offset, this.limit, this.total, this.hasMore);
        }

        public String PagingBuilder() {
            return "Paging.PagingBuilder(offset=" + this.offset + ", limit=" + this.limit + ", total=" + this.total + ", hasMore=" + this.hasMore + ")";
        }
    }
}
