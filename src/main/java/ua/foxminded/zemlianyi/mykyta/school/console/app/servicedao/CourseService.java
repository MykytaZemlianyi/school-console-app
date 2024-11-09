package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

public interface CourseService {
    Course addNewCourse(Course course);

    List<Course> addMultipleCourses(List<Course> courseList);

    List<Course> getCourses();

    List<Course> getCoursesForStudent(Integer studentId);

    Course findById(Integer courseId);

}
