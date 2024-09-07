package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class StudentDbManagerImpl implements StudentDbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(StudentDbManagerImpl.class.getName());

    public StudentDbManagerImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Student> addMultipleStudents(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.STUDENT_LIST_NAME);

        return studentList.stream().map(student -> {
            try {
                return addNewStudent(student);

            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

    }

    public Student addNewStudent(Student student) {
        Student newStudent = student;
        if (newStudent == null || !newStudent.verify()) {
            logger.warn(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_STUDENT,
                        Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, newStudent.getFirstName());
            preparedStatement.setString(2, newStudent.getLastName());
            if (newStudent.getGroupId() != null) {
                preparedStatement.setInt(3, newStudent.getGroupId());
            } else {
                preparedStatement.setNull(3, java.sql.Types.INTEGER);
            }
            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    newStudent.setStudentId(resultSet.getInt(1));
                    logger.debug("student_id: {}. for student: {}", newStudent.getStudentId(),
                            newStudent.getFirstName());
                    return newStudent;
                }
            }

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n first name: {}, \n last name: {}", e,
                    newStudent.getFirstName(), newStudent.getLastName());
        }
        return newStudent;
    }

    public void updateStudentGroupRelationsInDB(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);

        studentList.stream().forEach(student -> {
            try {
                assignStudentToGroup(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
            }

        });
    }

    public void assignStudentToGroup(Student student) {

        if (student == null || student.getStudentId() == null || student.getGroupId() == null) {
            logger.error(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement(Constants.UPDATE_GROUP_ID_IN_STUDENT)) {

            preparedStatement.setInt(1, student.getGroupId());
            preparedStatement.setInt(2, student.getStudentId());
            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);

            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            logger.error("error when updating student: {},{}", student, e);
        }
    }

    public void updateStudentCourseRelationsInDB(List<Student> studentList) {
        ListVerifyer.verifyList(studentList, Constants.COURSE_LIST_NAME);
        studentList.stream().forEach(student -> {
            try {
                assignStudentToCourses(student);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.STUDENT_OBJECT_SKIP_MSG, student, e);
            }
        });
    }

    public void assignStudentToCourses(Student student) {
        if (student == null || student.getStudentId() == null || student.getCourseIdList() == null
                || student.getCourseIdList().isEmpty()) {
            logger.warn(Constants.STUDENT_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_OBJECT_INVALID_MSG);
        }

        List<Integer> studentCourseList = student.getCourseIdList();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement(Constants.INSERT_INTO_STUDENT_COURSES)) {
            for (int j = 0; j < studentCourseList.size(); j++) {

                preparedStatement.setInt(1, student.getStudentId());
                preparedStatement.setInt(2, studentCourseList.get(j));
                logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
                preparedStatement.addBatch();
            }
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            logger.error("there is an error occured when updating student-course relations - {}, {}", student, e);
        }

    }

    public void removeStudentFromCourse(Integer studentId, Integer courseId) {

        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }
        if (courseId == null) {
            logger.error(Constants.COURSE_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement(Constants.DELETE_STUDENT_FROM_COURSE)) {

            preparedStatement.setInt(1, studentId);
            preparedStatement.setInt(2, courseId);

            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n student ID : {}", e, studentId);
        }

    }

    public List<Student> findStudentsByCourseName(String courseName) {
        List<Student> studentList = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.FIND_STUDENTS_IN_COURSE)) {
            preparedStatement.setString(1, courseName);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    Student student = new Student();
                    student.setStudentId(resultSet.getInt("student_id"));
                    student.setFirstName(resultSet.getString("student_first_name"));
                    student.setLastName(resultSet.getString("student_last_name"));
                    studentList.add(student);
                }
            }

        } catch (SQLException e) {
            logger.error("Error when searching for student with course name {} students, {}, ", courseName, e);
        }
        return studentList;
    }

    public void deleteStudent(Integer studentId) {
        if (studentId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_ID_NULL_MSG);
        }

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.DELETE_STUDENT)) {

            preparedStatement.setInt(1, studentId);
            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            logger.error("there is an error occured when deleting student - {} ,\n student ID : {}", e, studentId);
        }
    }

    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId) {
        if (courseId == null) {
            logger.error(Constants.STUDENT_ID_NULL_MSG);
            throw new IllegalArgumentException(Constants.COURSE_ID_NULL_MSG);
        }
        List<Student> studentList = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE)) {

            preparedStatement.setInt(1, courseId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    Student student = new Student();
                    student.setStudentId(resultSet.getInt("student_id"));
                    student.setFirstName(resultSet.getString("student_first_name"));
                    student.setLastName(resultSet.getString("student_last_name"));
                    studentList.add(student);
                }
            }

        } catch (SQLException e) {
            logger.error("Error when searching for student with group name {} students, {}", courseId, e);

        }
        return studentList;
    }
}
