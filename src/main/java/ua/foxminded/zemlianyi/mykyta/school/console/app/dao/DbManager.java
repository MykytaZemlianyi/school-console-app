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

public class DbManager {
    DataSource dataSource;
    private static Logger logger = LogManager.getLogger(DbManager.class.getName());

    public DbManager(DataSource dataSource) {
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

        Connection connection = null;
        Statement statement = null;

        try {

            connection = dataSource.getConnection();

            statement = connection.createStatement();

            for (String query : queryList) {
                logger.info("executing statement - {}", query);
                statement.addBatch(query);
            }
            statement.executeBatch();

        } catch (SQLException e) {
            logger.error("There is an error occured when connecting to database - {}: {}, {}", e, connection,
                    statement);
        } finally {
            try {

                if (statement != null) {
                    statement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, statement);
            }
        }

    }

    public void fillGroupTableWithGeneratedData(List<Group> groupList) {
        verifyGroupList(groupList);

        for (int i = 0; i < groupList.size(); i++) {
            Group group = groupList.get(i);
            addNewGroup(group);
            groupList.set(i, group);
        }
    }

    public void addNewGroup(Group group) {
        if (group == null) {
            logger.error("grooup object is null");
            throw new IllegalArgumentException("group object is null");
        }
        if (!group.verify()) {
            logger.warn("Group object - {} name: {}, doesn't match the regular expression - {}", group, group.getName(),
                    Constants.GROUP_NAME_REGEX);
            return;
        }
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection = dataSource.getConnection();

            preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_GROUPS,
                    Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, group.getName());
            logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();
            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                group.setGroupId(resultSet.getInt(1));

                logger.info("group_id: {} for group: {}", group.getGroupId(), group.getName());
            }

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n name: {}", e, group.getName());
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }

                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }
    }

    public void fillStudentTableWithGeneratedData(List<Student> studentList) {

        verifyStudentList(studentList);

        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            addNewStudent(student);
            studentList.set(i, student);
        }
    }

    public void addNewStudent(Student student) {
        if (!student.verify()) {
            logger.warn("Student object is null");
            return;
        }

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = dataSource.getConnection();

            preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_STUDENT,
                    Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, student.getFirstName());
            preparedStatement.setString(2, student.getLastName());
            if (student.getGroupId() != null) {
                preparedStatement.setInt(3, student.getGroupId());
            } else {
                preparedStatement.setNull(3, java.sql.Types.INTEGER);
            }

            logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

            resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                student.setStudentId(resultSet.getInt(1));
                logger.info("student_id: {}. for student: {}", student.getStudentId(), student.getFirstName());
            }
        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n first name: {}, \n last name: {}", e,
                    student.getFirstName(), student.getLastName());
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }

                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }
    }

    public void fillCourseTableWithGeneratedData(List<Course> courseList) {

        verifyCourseList(courseList);

        for (int i = 0; i < courseList.size(); i++) {
            Course course = courseList.get(i);

            if (!course.verify()) {
                logger.warn("Course object is null");
                continue;
            }

            Connection connection = null;
            PreparedStatement preparedStatement = null;
            ResultSet resultSet = null;

            try {
                connection = dataSource.getConnection();

                preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_COURSE,
                        Statement.RETURN_GENERATED_KEYS);
                preparedStatement.setString(1, course.getName());
                preparedStatement.setString(2, course.getCourseDescription());

                logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);

                preparedStatement.executeUpdate();
                resultSet = preparedStatement.getGeneratedKeys();
                if (resultSet.next()) {
                    course.setCourseId(resultSet.getInt(1));
                }

                courseList.set(i, course);
            } catch (SQLException e) {
                logger.error("there is an error occured - {} ,\n  name: {}", e, course.getName());
            } finally {
                try {
                    if (resultSet != null) {
                        resultSet.close();
                    }

                    if (preparedStatement != null) {
                        preparedStatement.close();
                    }
                    if (connection != null) {
                        connection.close();
                    }

                } catch (SQLException e) {
                    logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
                }
            }
        }
    }

    public void updateStudentGroupRelationsInDB(List<Student> studentList) {
        verifyStudentList(studentList);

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
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = dataSource.getConnection();

            preparedStatement = connection.prepareStatement(Constants.UPDATE_GROUP_ID_IN_STUDENT);
            preparedStatement.setInt(1, student.getGroupId());
            preparedStatement.setInt(2, student.getStudentId());
            logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);

            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            logger.error("error when updating student: {},{},{},{}", student, connection, preparedStatement, e);
        } finally {
            try {
                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }
    }

    public void updateStudentCourseRelationsInDB(List<Student> studentList) {
        verifyStudentList(studentList);

        for (int i = 0; i < studentList.size(); i++) {
            Student student = studentList.get(i);
            assignStudentToCourses(student);
        }
    }

    public void assignStudentToCourses(Student student) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        List<Integer> studentCourseList = student.getCourseIdList();

        for (int j = 0; j < studentCourseList.size(); j++) {
            try {
                connection = dataSource.getConnection();

                preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_STUDENT_COURSES);
                preparedStatement.setInt(1, student.getStudentId());
                preparedStatement.setInt(2, studentCourseList.get(j));
                logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);

                preparedStatement.executeUpdate();
            } catch (SQLException e) {
                logger.error("there is an error occured when updating student-course relations - {}, {}", student, e);
            } finally {
                try {

                    if (preparedStatement != null) {
                        preparedStatement.close();
                    }
                    if (connection != null) {
                        connection.close();
                    }

                } catch (SQLException e) {
                    logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
                }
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
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = dataSource.getConnection();

            preparedStatement = connection.prepareStatement(Constants.DELETE_STUDENT_FROM_COURSE);
            preparedStatement.setInt(1, studentId);
            preparedStatement.setInt(2, courseId);

            logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n student ID : {}", e, studentId);
        } finally {
            try {
                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }

    }

    private void verifyStudentList(List<Student> studentList) {
        if (studentList == null || studentList.isEmpty()) {
            logger.error("Student list is null or empty");
            throw new IllegalArgumentException("Student list is null or empty");
        }
    }

    private void verifyGroupList(List<Group> groupList) {
        if (groupList == null || groupList.isEmpty()) {
            logger.error("Group list is null - {}", groupList);
            throw new IllegalArgumentException("group list is null");
        }
    }

    private void verifyCourseList(List<Course> courseList) {
        if (courseList == null || courseList.isEmpty()) {
            logger.error("Course list is null or empty");
            throw new IllegalArgumentException("Course list is null or empty");
        }

    }

    public List<Group> findGroupsWithStudentCount(int studentCount) {
        List<Group> groupList = new ArrayList<>();

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = dataSource.getConnection();
            preparedStatement = connection.prepareStatement(Constants.FIND_GROUPS_BY_STUDENT_COUNT);
            preparedStatement.setInt(1, studentCount);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                Group group = new Group();
                group.setGroupId(resultSet.getInt("group_id"));
                group.setName(resultSet.getString("group_name"));
                group.setStudentCount(resultSet.getInt("student_count"));
                groupList.add(group);
            }

        } catch (SQLException e) {
            logger.error("Error when searching for groups with {} students, {}, {}", studentCount, e, resultSet);
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }

                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }
        return groupList;
    }

    public List<Student> findStudentsByGroupName(String groupName) {
        List<Student> studentList = new ArrayList<>();

        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = dataSource.getConnection();
            preparedStatement = connection.prepareStatement(Constants.FIND_STUDENTS_IN_GROUP);
            preparedStatement.setString(1, groupName);
            resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                Student student = new Student();
                student.setStudentId(resultSet.getInt("student_id"));
                student.setFirstName(resultSet.getString("student_first_name"));
                student.setLastName(resultSet.getString("student_last_name"));
                student.setGroupId(resultSet.getInt("group_id"));
                studentList.add(student);
            }

        } catch (SQLException e) {
            logger.error("Error when searching for student with group name {} students, {}, {}", groupName, e,
                    resultSet);
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }

                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }
        return studentList;
    }

    public void deleteStudent(Integer studentId) {
        if (studentId == null) {
            logger.error("studentId s null");
            throw new IllegalArgumentException("studentId is null");
        }
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = dataSource.getConnection();

            preparedStatement = connection.prepareStatement(Constants.DELETE_STUDENT);
            preparedStatement.setInt(1, studentId);

            logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n student ID : {}", e, studentId);
        } finally {
            try {
                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }

            } catch (SQLException e) {
                logger.error(Constants.LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG, e, connection, preparedStatement);
            }
        }
    }

}
