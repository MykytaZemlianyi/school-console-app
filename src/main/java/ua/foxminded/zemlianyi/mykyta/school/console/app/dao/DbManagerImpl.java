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
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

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

            queryList.stream().forEach(query -> {
                logger.debug("Executing statement - {}", query);
                try {
                    statement.addBatch(query);
                } catch (SQLException e) {
                    logger.error("error when adding to batch statement -{}", e);
                }
            });

            statement.executeBatch();

        } catch (SQLException e) {
            logger.error("There was an error connecting to the database", e);
        }

    }

    public List<Course> fillCourseTableFromCourseList(List<Course> courseList) {
        verifyList(courseList, Constants.COURSE_LIST_NAME);

        List<Course> updatedCourseList = new ArrayList<>();

        courseList.stream().forEach(course -> {
            Course updatedCourse = addNewCourse(course);
            updatedCourseList.add(updatedCourse);
        });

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

    public static void verifyList(List<?> list, String listName) {
        if (list == null || list.isEmpty()) {
            logger.error("{} is null or empty", listName);
            throw new IllegalArgumentException(listName + "list is null or empty");
        }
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
