package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

public interface CourseService {
    Course addNew(Course course);

    List<Course> addMultiple(List<Course> courseList);

    List<Course> findAll();

    List<Course> findForStudent(Integer studentId);

    Course findById(Integer courseId);

}
