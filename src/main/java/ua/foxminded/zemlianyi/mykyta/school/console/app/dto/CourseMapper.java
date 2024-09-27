package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper implements RowMapper<Course> {

    @Override
    public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
        Course course = new Course();
        course.setCourseId(rs.getInt("course_id"));
        course.setName(rs.getString("course_name"));
        course.setCourseDescription(rs.getString("course_description"));
        return course;
    }

}
