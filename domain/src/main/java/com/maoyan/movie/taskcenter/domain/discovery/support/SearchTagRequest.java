package com.maoyan.movie.taskcenter.domain.discovery.support;

/**
 * 搜索标签请求，每个字段设置为null表示不使用该条件，否则传入对应的合法参数
 */
public class SearchTagRequest {

    private Integer tagId; // id 精确
    private String name; // 名称 like

    private String creatorMis; // 创建人 精确
    private String updaterMis; // 更新人 精确

    private Integer offset; // 分页位置
    private Integer limit; // 分页大小

    private String sort;
    private Boolean sortReverse; // false: aes, true: desc;

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer id) {
        this.tagId = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreatorMis() {
        return creatorMis;
    }

    public void setCreatorMis(String creatorMis) {
        this.creatorMis = creatorMis;
    }

    public String getUpdaterMis() {
        return updaterMis;
    }

    public void setUpdaterMis(String updaterMis) {
        this.updaterMis = updaterMis;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public Boolean getSortReverse() {
        return sortReverse;
    }

    public void setSortReverse(Boolean sortReverse) {
        this.sortReverse = sortReverse;
    }

    @Override
    public String toString() {
        return "SearchTagRequest{" +
                "tagId=" + tagId +
                ", name='" + name + '\'' +
                ", creatorMis='" + creatorMis + '\'' +
                ", updaterMis='" + updaterMis + '\'' +
                ", offset=" + offset +
                ", limit=" + limit +
                ", sort='" + sort + '\'' +
                ", sortReverse=" + sortReverse +
                '}';
    }
}
