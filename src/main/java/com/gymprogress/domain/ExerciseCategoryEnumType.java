package com.gymprogress.domain;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.usertype.UserType;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class ExerciseCategoryEnumType implements UserType<ExerciseCategory> {

    @Override
    public int getSqlType() {
        return Types.OTHER;
    }

    @Override
    public Class<ExerciseCategory> returnedClass() {
        return ExerciseCategory.class;
    }

    @Override
    public ExerciseCategory nullSafeGet(ResultSet rs, int position, SharedSessionContractImplementor session, Object owner) throws SQLException {
        String value = rs.getString(position);
        return value == null ? null : ExerciseCategory.valueOf(value);
    }

    @Override
    public void nullSafeSet(PreparedStatement st, ExerciseCategory value, int index, SharedSessionContractImplementor session) throws SQLException {
        if (value == null) {
            st.setNull(index, Types.OTHER);
        } else {
            st.setObject(index, value.name(), Types.OTHER);
        }
    }

    @Override
    public boolean equals(ExerciseCategory x, ExerciseCategory y) { return x == y; }

    @Override
    public int hashCode(ExerciseCategory x) { return x == null ? 0 : x.hashCode(); }

    @Override
    public ExerciseCategory deepCopy(ExerciseCategory value) { return value; }

    @Override
    public boolean isMutable() { return false; }

    @Override
    public Serializable disassemble(ExerciseCategory value) { return value; }

    @Override
    public ExerciseCategory assemble(Serializable cached, Object owner) { return (ExerciseCategory) cached; }

    @Override
    public ExerciseCategory replace(ExerciseCategory detached, ExerciseCategory managed, Object owner) { return detached; }
}
