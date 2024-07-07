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
                logger.error("Unable to close connection or statement - {}: {}, {}", e, connection, statement);
            }
        }

    }

    public void fillTableWithGeneratedData(List<Object> objectList) {
        if (objectList == null) {
            logger.error("List is null - {}", objectList);
            throw new IllegalArgumentException("List is null");
        }

        for (Object object : objectList) {

            if (!validateObject(object)) {
                break;
            }

            Connection connection = null;
            PreparedStatement preparedStatement = null;

            if (object.getClass().equals(Group.class)) {
                Group group = (Group) object;
                try {
                    connection = dataSource.getConnection();

                    preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_GROUPS);
                    preparedStatement.setInt(1, group.getId());
                    preparedStatement.setString(2, group.getName());

                    logger.info("executing prepared statement - {}", preparedStatement);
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
                        logger.error("Unable to close connection or statement - {}: {}, {}", e, connection,
                                preparedStatement);
                    }
                }
            }

            else if (object.getClass().equals(Course.class)) {
                Course course = (Course) object;
                try {
                    connection = dataSource.getConnection();

                    preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_COURSE);
                    preparedStatement.setInt(1, course.getCourseId());
                    preparedStatement.setString(2, course.getName());
                    preparedStatement.setString(3, course.getCourseDescription());

                    logger.info("executing prepared statement - {}", preparedStatement);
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
                        logger.error("Unable to close connection or statement - {}: {}, {}", e, connection,
                                preparedStatement);
                    }
                }
            } else if (object.getClass().equals(Student.class)) {
                Student student = (Student) object;

                try {
                    connection = dataSource.getConnection();

                    preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_STUDENT);
                    preparedStatement.setInt(1, student.getId());
                    preparedStatement.setString(2, student.getFirstName());
                    preparedStatement.setString(3, student.getLastName());

                    logger.info("executing prepared statement - {}", preparedStatement);
                    preparedStatement.executeUpdate();
                } catch (SQLException e) {
                    logger.error(
                            "there is an error occured - {} ,\n student id:{}, \n first name: {}, \n last name: {}", e,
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
                        logger.error("Unable to close connection or statement - {}: {}, {}", e, connection,
                                preparedStatement);
                    }
                }
            }
        }

    }

    private boolean validateObject(Object object) {
        if (object == null) {
            logger.warn("object is null");
            return false;
        }
        if (!(object.getClass().equals(Course.class) || object.getClass().equals(Student.class))
                || object.getClass().equals(Group.class)) {
            logger.warn("Object {}, in list has unappropriate class type", object);
            return false;
        }
        return true;
    }

}
