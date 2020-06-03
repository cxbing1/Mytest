package com.maoyan.movie.taskcenter.dao.fieldhandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class JsonFieldHandler<T> implements TypeHandler<T>, IJsonField<T> {
    private static Logger logger = LoggerFactory.getLogger(JsonFieldHandler.class);

    @Override
    public void setParameter(PreparedStatement ps, int i, T parameter, JdbcType jdbcType) throws SQLException {
        try {
            if (parameter != null) {
                ps.setString(i, JSON.toJSONString(parameter));
                return;
            }
        } catch (Exception e) {
            logger.error("setParameter", e);
        }
        ps.setString(i, "");
    }

    @Override
    public T getResult(ResultSet rs, String columnName) throws SQLException {
        String str = rs.getString(columnName);
        return getJsonObject(str);
    }

    @Override
    public T getResult(ResultSet rs, int columnIndex) throws SQLException {
        String str = rs.getString(columnIndex);
        return getJsonObject(str);
    }

    @Override
    public T getResult(CallableStatement cs, int columnIndex) throws SQLException {
        String str = cs.getString(columnIndex);
        return getJsonObject(str);
    }

    @Override
    public T getJsonObject(String str) {
        if (StringUtils.isEmpty(str)) {
            return null;
        }
        try {
            Class<T> cls = getCls();
            if (cls != null) {
                return (T) JSON.parseObject(str, getCls());
            }
            TypeReference<T> type = getType();
            if (type != null) {
                return (T) JSON.parseObject(str, type);
            }
            throw new RuntimeException("invalid JsonFieldHandler implemention, must override getCls or getType");
        } catch (Exception e) {
            logger.error("getJsonObject {} ", str, e);
            return null;
        }
    }

    public Class<T> getCls() {
        return null;
    }

    public TypeReference<T> getType() {
        return null;
    }
}
