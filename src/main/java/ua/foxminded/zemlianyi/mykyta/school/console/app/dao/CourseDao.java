package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public interface CourseDao extends JpaRepository<Course, Integer> {

    @Query(Constants.FIND_COURSES_FOR_STUDENT)
    List<Course> findCoursesForStudent(@Param("studentId") Integer studentId);
}
