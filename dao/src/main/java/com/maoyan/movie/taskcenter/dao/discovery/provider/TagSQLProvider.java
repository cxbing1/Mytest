package com.maoyan.movie.taskcenter.dao.discovery.provider;

import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

public class TagSQLProvider {

    // 搜索标签，有其他参数也可以加进来
    public String searchTags(SearchTagRequest searchTagRequest) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM("discovery_tag");

        onWhereSearch(sql, searchTagRequest, false);

        return sql.toString();
    }

    public String searchTagsCount(SearchTagRequest searchTagRequest) {
        SQL sql = new SQL();
        sql.SELECT("COUNT(*)");
        sql.FROM("discovery_tag");

        onWhereSearch(sql, searchTagRequest, true);

        return sql.toString();
    }

    private void onWhereSearch(SQL sql, SearchTagRequest searchTagRequest, boolean isSelectCount) {
        sql.WHERE("deleted = 0");

        if (searchTagRequest.getTagId() != null && searchTagRequest.getTagId() > 0) {
            sql.WHERE("id = #{tagId}");
        }
        if (StringUtils.isNotBlank(searchTagRequest.getName())) {
            sql.WHERE("name LIKE '%" + searchTagRequest.getName() + "%'");
        }

        if (StringUtils.isNotBlank(searchTagRequest.getCreatorMis())) {
            sql.WHERE("creator_mis LIKE '%" + searchTagRequest.getCreatorMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchTagRequest.getUpdaterMis())) {
            sql.WHERE("updater_mis LIKE '%" + searchTagRequest.getUpdaterMis() + "%'");
        }

        if (!isSelectCount) {
            String order = "";
            if (StringUtils.isNotBlank(searchTagRequest.getSort())) {
                order = searchTagRequest.getSort();
                if (searchTagRequest.getSortReverse() != null && searchTagRequest.getSortReverse()) {
                    order = order + " DESC";
                }
            }
            if (searchTagRequest.getOffset() != null && searchTagRequest.getOffset() >= 0 &&
                    searchTagRequest.getLimit() != null && searchTagRequest.getLimit() > 0) {
                order = order + " LIMIT " + searchTagRequest.getOffset() + ", " + searchTagRequest.getLimit();
            }
            if (StringUtils.isNotBlank(order)) {
                sql.ORDER_BY(order);
            }
        }
    }
}
