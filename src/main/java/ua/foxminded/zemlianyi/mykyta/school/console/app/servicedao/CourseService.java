package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

public interface CourseService {
    public Course addNewCourse(Course course);

    public List<Course> addMultipleCourses(List<Course> courseList);

    public List<Course> getCourses();

    public List<Course> getCoursesForStudent(Integer studentId);
}
