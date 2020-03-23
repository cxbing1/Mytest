package com.maoyan.movie.taskcenter.dao.discover.provider;

import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

public class TagSQLProvider {

    // 搜索标签，有其他参数也可以加进来
    public String searchTags(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM("discover_tag");

        sql.WHERE("deleted = 0");

        String name = (String)params.get("name");
        if (StringUtils.isNotBlank(name)) {
            sql.WHERE("name LIKE '%" + name + "%'");
        }

        return sql.toString();
    }
}
