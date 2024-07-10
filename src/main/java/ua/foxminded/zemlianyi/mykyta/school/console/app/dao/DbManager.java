package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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
        if (groupList == null || groupList.isEmpty()) {
            logger.error("Group list is null - {}", groupList);
            throw new IllegalArgumentException("group list is null");
        }

        for (Group group : groupList) {
            if (!group.verify()) {
                logger.warn("Group object - {} name: {}, doesn't match the regular expression - {}", group,
                        group.getName(), Constants.GROUP_NAME_REGEX);
                continue;
            }

            Connection connection = null;
            PreparedStatement preparedStatement = null;

            try {
                connection = dataSource.getConnection();

                preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_GROUPS);
                preparedStatement.setInt(1, group.getId());
                preparedStatement.setString(2, group.getName());

                logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
                preparedStatement.executeUpdate();
            } catch (SQLException e) {
                logger.error("there is an error occured - {} ,\n group id:{}, name: {}", e, group.getId(),
                        group.getName());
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

    public void fillStudentTableWithGeneratedData(List<Student> studentList) {
        if (studentList == null || studentList.isEmpty()) {
            logger.error("Student list is null or empty");
            throw new IllegalArgumentException("Student list is null or empty");
        }

        for (Student student : studentList) {
            if (!student.verify()) {
                logger.warn("Student object is null");
                continue;
            }

            Connection connection = null;
            PreparedStatement preparedStatement = null;

            try {
                connection = dataSource.getConnection();

                preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_STUDENT);
                preparedStatement.setInt(1, student.getId());
                preparedStatement.setInt(2, student.getGroupId());
                preparedStatement.setString(3, student.getFirstName());
                preparedStatement.setString(4, student.getLastName());

                logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
                preparedStatement.executeUpdate();
            } catch (SQLException e) {
                logger.error("there is an error occured - {} ,\n student id:{}, \n first name: {}, \n last name: {}", e,
                        student.getId(), student.getFirstName(), student.getLastName());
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

    public void fillCourseTableWithGeneratedData(List<Course> courseList) {
        if (courseList == null || courseList.isEmpty()) {
            logger.error("Course list is null or empty");
            throw new IllegalArgumentException("Course list is null or empty");
        }

        for (Course course : courseList) {
            if (!course.verify()) {
                logger.warn("Course object is null");
                continue;
            }

            Connection connection = null;
            PreparedStatement preparedStatement = null;

            try {
                connection = dataSource.getConnection();

                preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_COURSE);
                preparedStatement.setInt(1, course.getCourseId());
                preparedStatement.setString(2, course.getName());
                preparedStatement.setString(3, course.getCourseDescription());

                logger.info(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
                preparedStatement.executeUpdate();
            } catch (SQLException e) {
                logger.error("there is an error occured - {} ,\n course id:{}, \n  name: {}, \n description: {}", e,
                        course.getCourseId(), course.getName(), course.getCourseDescription());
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

}
