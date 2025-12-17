package com.trippick.handler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import com.fasterxml.jackson.databind.ObjectMapper;

//List<String>을 DB의 String(JSON 포맷)으로 변환해주는 핸들러
@MappedTypes(List.class)
public class JsonTypeHandler extends BaseTypeHandler<List<String>> {

	private static final ObjectMapper mapper = new ObjectMapper();

	@Override
	public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
			throws SQLException {
		try {
			// Java List -> JSON String 변환 후 DB 저장
			ps.setString(i, mapper.writeValueAsString(parameter));
		} catch (Exception e) {
			throw new SQLException("리스트 데이터를 JSON 문자열로 변환하는 중 오류가 발생했습니다.", e);
		}
	}

	@Override
	public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
		return jsonToList(rs.getString(columnName));
	}

	@Override
	public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
		return jsonToList(rs.getString(columnIndex));
	}

	@Override
	public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
		return jsonToList(cs.getString(columnIndex));
	}

	private List<String> jsonToList(String json) throws SQLException {
		if (json == null || json.isEmpty()) {
			return null;
		}
		try {
			// DB JSON String -> Java List 복원
			return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, String.class));
		} catch (Exception e) {
			throw new SQLException("JSON 문자열을 리스트 데이터로 복원하는 중 오류가 발생했습니다.", e);
		}
	}

}
