package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class StudentDbManagerImpl implements StudentDbManager {
    private static Logger logger = LogManager.getLogger(StudentDbManagerImpl.class);
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Student> studentMapper;

    public StudentDbManagerImpl(JdbcTemplate jdbcTemplate, RowMapper<Student> studentMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.studentMapper = studentMapper;
    }

    /**
     * Adds a new student to the database.
     * 
     * @param student The student to be added. Must not be null and should have
     *                valid fields (i.e., first name and last name).
     * @return The student object with an updated student ID if successfully added;
     *         otherwise, returns the original student object.
     */
    public Student addNewStudent(Student student) {
        Student newStudent = student;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        int rowsAffected = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(Constants.INSERT_INTO_STUDENT,
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, newStudent.getFirstName());
            ps.setString(2, newStudent.getLastName());

            if (newStudent.getGroupId() == null) {
                ps.setNull(3, Types.INTEGER);
                logger.debug("GroupId is set to null");
            } else {
                ps.setInt(3, newStudent.getGroupId());
                logger.debug("GroupId is set to {}", newStudent.getGroupId());
            }
            return ps;
        }, keyHolder);
        if (rowsAffected != 0) {
            newStudent.setStudentId((Integer) keyHolder.getKey());
            logger.debug("Student ID - {}", student.getStudentId());
            logger.debug(Constants.UPDATE_SUCCESS_LOG, rowsAffected);
            return newStudent;
        } else {
            logger.debug(Constants.UPDATE_ERROR_LOG, rowsAffected);
            return null;
        }
    }

    /**
     * Assigns a student to a group in the database.
     * 
     * @param student The student to be assigned to a group. Must not be null and
     *                should have valid student ID and group ID.
     * @return
     */
    public int assignStudentToGroup(Student student) {
        return jdbcTemplate.update(Constants.UPDATE_GROUP_ID_IN_STUDENT, student.getGroupId(), student.getStudentId());
    }

    /**
     * Assigns a student to multiple courses in the database.
     * 
     * @param student The student to be assigned to courses. Must not be null and
     *                should have a valid student ID and a non-empty list of course
     *                IDs.
     */
    public int[][] assignStudentToCourses(Student student) {
        return jdbcTemplate.batchUpdate(Constants.INSERT_INTO_STUDENT_COURSES, student.getCourseIdList(),
                student.getCourseIdList().size(), (preparedStatement, courseId) -> {
                    preparedStatement.setInt(1, student.getStudentId());
                    preparedStatement.setInt(2, courseId);
                });

    }

    /**
     * Removes a student from a specific course in the database.
     * 
     * @param studentId The ID of the student to be removed. Must not be null.
     * @param courseId  The ID of the course from which the student is to be
     *                  removed. Must not be null.
     * @throws IllegalArgumentException if either student ID or course ID is null.
     */
    public int removeStudentFromCourse(Integer studentId, Integer courseId) {
        return jdbcTemplate.update(Constants.DELETE_STUDENT_FROM_COURSE, studentId, courseId);
    }

    /**
     * Finds and returns a list of students who are enrolled in a course with the
     * given name.
     * 
     * @param courseName The name of the course to search for. Must not be null.
     * @return A list of students enrolled in the specified course.
     */
    public List<Student> findStudentsByCourseName(String courseName) {
        return jdbcTemplate.query(Constants.FIND_STUDENTS_IN_COURSE, studentMapper, courseName);
    }

    /**
     * Deletes a student from the database based on the provided student ID.
     * 
     * @param studentId The ID of the student to be deleted. Must not be null.
     * @throws IllegalArgumentException if the student ID is null.
     */
    public int deleteStudent(Integer studentId) {
        return jdbcTemplate.update(Constants.DELETE_STUDENT, studentId);
    }

    /**
     * Finds and returns a list of students who are not enrolled in the course with
     * the given ID.
     * 
     * @param courseId The ID of the course to search for. Must not be null.
     * @return A list of students not enrolled in the specified course.
     * @throws IllegalArgumentException if the course ID is null.
     */
    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId) {
        return jdbcTemplate.query(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE, studentMapper, courseId);
    }

    @Override
    public Student findById(Integer studentId) {
        return jdbcTemplate.queryForObject(Constants.FIND_STUDENT_BY_ID, studentMapper, studentId);
    }

}
