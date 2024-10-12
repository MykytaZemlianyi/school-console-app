package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class CourseServiceImpl implements CourseService {
    private static Logger logger = LogManager.getLogger(CourseServiceImpl.class.getName());
    CourseDbManager courseDbManager;

    public CourseServiceImpl(CourseDbManager courseDbManager) {
        this.courseDbManager = courseDbManager;
    }

    @Override
    public Course addNewCourse(Course course) {
        logger.info("Adding new course - {}", course);
        if (course == null || !course.verify()) {
            logger.warn(Constants.COURSE_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.COURSE_OBJECT_INVALID_MSG);
        }
        try {
            return courseDbManager.addNewCourse(course);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            throw new IllegalArgumentException(Constants.ADD_COURSE_ERROR);
        }
    }

    /**
     * Adds multiple courses to the database.
     * 
     * @param courseList List of courses to be added.
     * @return A list of successfully added courses. Contains only those courses
     *         that were added successfully.
     */
    @Override
    public List<Course> addMultipleCourses(List<Course> courseList) {
        ListVerifyer.verifyList(courseList, "courseList");

        return courseList.stream().map(course -> {
            try {
                return addNewCourse(course);
            } catch (IllegalArgumentException e) {
                logger.warn("Skipping course object -{}", e.getMessage());
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public List<Course> getCourses() {
        logger.info("Getting courses");
        List<Course> courseList = new ArrayList<>();
        try {
            courseList = courseDbManager.getCourses();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
        }
        return courseList;
    }

    @Override
    public List<Course> getCoursesForStudent(Integer studentId) {
        logger.info("getting courses for student with ID: {}", studentId);
        List<Course> courseList = new ArrayList<>();
        try {
            courseList = courseDbManager.getCoursesForStudent(studentId);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
        }
        return courseList;
    }
}
