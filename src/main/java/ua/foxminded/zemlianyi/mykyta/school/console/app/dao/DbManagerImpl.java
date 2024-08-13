package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class DbManagerImpl implements DbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(DbManagerImpl.class.getName());

    public DbManagerImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void executeSqlBatchStatements(List<String> queryList) {
        if (queryList == null) {
            logger.error("query list is null");
            throw new IllegalArgumentException("query list should not be null");
        }
        if (queryList.isEmpty()) {
            logger.warn("DB didn't update - query list is empty");
            return;
        }

        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {

            for (String query : queryList) {
                logger.debug("Executing statement - {}", query);
                statement.addBatch(query);
            }

            statement.executeBatch();

        } catch (SQLException e) {
            logger.error("There was an error connecting to the database", e);
        }

    }

    public List<Group> fillGroupTableFromList(List<Group> groupList) {
        verifyList(groupList, "Group list");
        List<Group> updatedGroupList = new ArrayList<>();
        for (Group group : groupList) {
            Group updatedGroup = addNewGroup(group);
            updatedGroupList.add(updatedGroup);
        }
        return groupList;
    }

    public Group addNewGroup(Group group) {
        if (group == null || !group.verifyName()) {
            logger.warn("Group object is invalid");
            return null;
        }

        Group updatedGroup = group;
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_GROUPS,
                        Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, updatedGroup.getGroupName());
            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    updatedGroup.setGroupId(resultSet.getInt(1));
                    logger.debug("group_id: {} for group: {}", updatedGroup.getGroupId(), updatedGroup.getGroupName());
                }
            }

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n name: {}", e, updatedGroup.getGroupName());
        }
        return updatedGroup;
    }

    public List<Student> fillStudentTableFromStudentList(List<Student> studentList) {
        verifyList(studentList, Constants.STUDENT_LIST_NAME);

        List<Student> updatedStudentList = new ArrayList<>();
        for (Student student : studentList) {
            Student updatedStudent = addNewStudent(student);
            updatedStudentList.add(updatedStudent);
        }
        return updatedStudentList;
    }

    public Student addNewStudent(Student student) {
        Student newStudent = student;
        if (newStudent == null || !newStudent.verify()) {
            logger.warn("Student object is invalid");
            return null;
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

    public List<Course> fillCourseTableFromCourseList(List<Course> courseList) {
        verifyList(courseList, Constants.COURSE_LIST_NAME);

        List<Course> updatedCourseList = new ArrayList<>();

        for (Course course : courseList) {
            Course updatedCourse = addNewCourse(course);

            updatedCourseList.add(updatedCourse);
        }
        return updatedCourseList;
    }

    public Course addNewCourse(Course course) {
        if (course == null || !course.verify()) {
            logger.warn("Course object is invalid");
            return null;
        }
        Course updatedCourse = course;

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_COURSE,
                        Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, course.getName());
            preparedStatement.setString(2, course.getCourseDescription());

            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);

            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys();) {
                if (resultSet.next()) {
                    updatedCourse.setCourseId(resultSet.getInt(1));
                }
            }

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n  name: {}", e, updatedCourse.getName());
        }
        return updatedCourse;
    }

    public void updateStudentGroupRelationsInDB(List<Student> studentList) {
        verifyList(studentList, Constants.COURSE_LIST_NAME);

        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            if (!student.verify()) {
                logger.warn("Student object is invalid");
                continue;
            }

            assignStudentToGroup(student);
        }

    }

    public void assignStudentToGroup(Student student) {

        if (student == null || student.getStudentId() == null || student.getGroupId() == null) {
            logger.error("student object is invalid");
            throw new IllegalArgumentException("student object is invalid");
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
        verifyList(studentList, Constants.COURSE_LIST_NAME);

        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            assignStudentToCourses(student);
        }
    }

    public void assignStudentToCourses(Student student) {

        List<Integer> studentCourseList = student.getCourseIdList();

        for (int j = 0; j < studentCourseList.size(); j++) {

            try (Connection connection = dataSource.getConnection();
                    PreparedStatement preparedStatement = connection
                            .prepareStatement(Constants.INSERT_INTO_STUDENT_COURSES)) {

                preparedStatement.setInt(1, student.getStudentId());
                preparedStatement.setInt(2, studentCourseList.get(j));
                logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
                preparedStatement.executeUpdate();
            } catch (SQLException e) {
                logger.error("there is an error occured when updating student-course relations - {}, {}", student, e);
            }
        }

    }

    public void removeStudentFromCourse(Integer studentId, Integer courseId) {

        if (studentId == null) {
            logger.error("studentId s null");
            throw new IllegalArgumentException("studentId is null");
        }
        if (courseId == null) {
            logger.error("courseId s null");
            throw new IllegalArgumentException("courseId is null");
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

    private void verifyList(List<?> list, String listName) {
        if (list == null || list.isEmpty()) {
            logger.error("{} is null or empty", listName);
            throw new IllegalArgumentException(listName + "list is null or empty");
        }
    }

    public List<Group> findGroupsWithStudentCount(int studentCount) {
        List<Group> groupList = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement(Constants.FIND_GROUPS_BY_STUDENT_COUNT)) {

            preparedStatement.setInt(1, studentCount);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    Group group = new Group();
                    group.setGroupId(resultSet.getInt("group_id"));
                    group.setGroupName(resultSet.getString("group_name"));
                    group.setStudentCount(resultSet.getInt("student_count"));
                    groupList.add(group);
                }
            }

        } catch (SQLException e) {
            logger.error("Error when searching for groups with {} students, {}", studentCount, e);
        }

        return groupList;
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
                    student.setGroupId(resultSet.getInt("course_id"));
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
            logger.error("studentId s null");
            throw new IllegalArgumentException("studentId is null");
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

    public List<Course> getCourses() {
        List<Course> courseList = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.GET_COURSE_TABLE)) {

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    Course course = new Course();
                    course.setCourseId(resultSet.getInt("course_id"));
                    course.setName(resultSet.getString("course_name"));

                    courseList.add(course);
                }
            }

        } catch (SQLException e) {
            logger.error("Error when getting course list -{}", e);
        }
        return courseList;
    }

    public List<Course> getCoursesForStudent(Integer studentId) {
        List<Course> courseList = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.FIND_COURSES_FOR_STUDENT)) {

            preparedStatement.setInt(1, studentId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    Course course = new Course();
                    course.setCourseId(resultSet.getInt("course_id"));
                    course.setName(resultSet.getString("course_name"));

                    courseList.add(course);
                }
            }

        } catch (SQLException e) {
            logger.error("Error when getting course list -{}", e);
        }

        return courseList;
    }
}
