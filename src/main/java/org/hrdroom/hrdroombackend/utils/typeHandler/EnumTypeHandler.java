package org.hrdroom.hrdroombackend.utils.typeHandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.lang.reflect.Method;
import java.sql.*;

public class EnumTypeHandler<E extends Enum<E>> extends BaseTypeHandler<E> {

    private final Class<E> type;
    private Method getMethod;

    public EnumTypeHandler(Class<E> type) {
        if (type == null) throw new IllegalArgumentException("Type argument cannot be null");
        this.type = type;

        try {
            this.getMethod = type.getMethod("getCode");
        } catch (NoSuchMethodException e) {
            try {
                this.getMethod = type.getMethod("getValue");
            } catch (NoSuchMethodException e2) {
                this.getMethod = null;
            }
        }
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, E parameter, JdbcType jdbcType) throws SQLException {
        try {
            if (getMethod != null) {
                Object value = getMethod.invoke(parameter);
                ps.setObject(i, value);
            } else {
                ps.setString(i, parameter.name());
            }
        } catch (Exception e) {
            throw new SQLException("Error getting value from enum " + type.getSimpleName(), e);
        }
    }

    @Override
    public E getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return convert(rs.getObject(columnName));
    }

    @Override
    public E getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return convert(rs.getObject(columnIndex));
    }

    @Override
    public E getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return convert(cs.getObject(columnIndex));
    }

    private E convert(Object value) {
        if (value == null) return null;

        for (E constant : type.getEnumConstants()) {
            try {
                Object constantValue = (getMethod != null) ? getMethod.invoke(constant) : constant.name();

                if (constantValue.toString().equals(value.toString())) {
                    return constant;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }
}
