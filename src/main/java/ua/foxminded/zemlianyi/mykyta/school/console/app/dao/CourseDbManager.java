package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

public interface CourseDbManager {

    Course addNewCourse(Course course);

    List<Course> getCourses();

    List<Course> getCoursesForStudent(Integer studentId);

    Course findById(Integer courseId);
}
