package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public interface StudentDao extends JpaRepository<Student, Integer> {
    @Query(Constants.FIND_STUDENTS_BY_COURSE_NAME)
    List<Student> findByCourseName(@Param("courseName") String courseName);

    @Query(Constants.FIND_UNENROLLED_STUDENTS_BY_COURSE_ID)
    List<Student> findUnenrolled(@Param("courseId") Integer courseId);

}
