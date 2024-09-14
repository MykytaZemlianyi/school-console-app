package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

public class StudentMapper implements RowMapper<Student> {

    @Override
    public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getInt("student_id"));
        student.setFirstName(rs.getString("student_first_name"));
        student.setLastName(rs.getString("student_last_name"));
        student.setGroupId(rs.getInt("group_id"));

        return student;
    }

}
