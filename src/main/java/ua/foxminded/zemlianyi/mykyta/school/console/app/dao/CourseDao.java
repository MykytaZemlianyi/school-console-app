package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

public interface CourseDao {

    Course persist(Course course);

    List<Course> findAll();

    List<Course> findForStudent(Integer studentId);

    Course findById(Integer courseId);
}
