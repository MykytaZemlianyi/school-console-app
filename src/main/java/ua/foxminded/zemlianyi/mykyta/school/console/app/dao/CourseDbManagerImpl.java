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
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;

@Component
public class CourseDbManagerImpl implements CourseDbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(CourseDbManagerImpl.class.getName());

    public CourseDbManagerImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Adds multiple courses to the database.
     * 
     * @param courseList List of courses to be added.
     * @return A list of successfully added courses. Contains only those courses
     *         that were added successfully.
     * @throws IllegalArgumentException if the courseList is null or empty.
     */
    @Override
    public List<Course> addMultipleCourses(List<Course> courseList) {
        ListVerifyer.verifyList(courseList, Constants.COURSE_LIST_NAME);

        return courseList.stream().map(course -> {
            try {
                return addNewCourse(course);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.COURSE_OBJECT_SKIP_MSG, e, course);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Adds a new course to the database.
     * 
     * @param course The course to be added. Must not be null and should have a
     *               valid name and description.
     * @return The course object with an updated course ID if successfully added;
     *         otherwise, returns the original course object.
     * @throws IllegalArgumentException if the course object is invalid.
     */
    @Override
    public Course addNewCourse(Course course) {
        if (course == null || !course.verify()) {
            logger.warn(Constants.COURSE_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.COURSE_OBJECT_INVALID_MSG);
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

    /**
     * Retrieves and returns a list of all courses from the database.
     * 
     * @return A list of all courses present in the database. Each course includes
     *         its ID and name.
     */
    @Override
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

    /**
     * Returns a list of courses that a specific student is enrolled in.
     * 
     * @param studentId The ID of the student whose courses are to be retrieved.
     * @return A list of courses that the specified student is enrolled in.
     * @throws IllegalArgumentException if the student ID is null.
     */
    @Override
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
