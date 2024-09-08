package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class CourseDbManagerImplTest {

    CourseDbManagerImpl courseDbManager;

    DataSource mockDataSource;
    Connection mockConnection;
    Statement mockStatement;
    PreparedStatement mockPreparedStatement;
    ResultSet mockResultSet;
    PGSimpleDataSource dataSource;
    Course course;

    @BeforeEach
    void setUp() throws Exception {

        course = new Course();
        course.setName("very good course");
        course.setCourseDescription("description of course");

        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        courseDbManager = new CourseDbManagerImpl(mockDataSource);

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString());
        lenient().doReturn(mockStatement).when(mockConnection).createStatement();

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");

    }

    @Test
    void addMultipleCourses_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = new Course();
        course1.setName("Math");

        Course course2 = new Course();
        course2.setName("Biology");

        List<Course> courseList = Arrays.asList(course1, course2);

        CourseDbManagerImpl coursedbManagerSpy = spy(courseDbManager);

        doReturn(course1).when(coursedbManagerSpy).addNewCourse(course1);
        doReturn(course2).when(coursedbManagerSpy).addNewCourse(course2);

        List<Course> updatedCourseList = coursedbManagerSpy.addMultipleCourses(courseList);

        verify(coursedbManagerSpy, times(2)).addNewCourse(any(Course.class));

        assertArrayEquals(courseList.toArray(), updatedCourseList.toArray());
    }

    @Test
    void addMultipleCourses_shouldThrowIllegalArgumentException_whenCourseListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addMultipleCourses(emptyStudentList);
        });
    }

    @Test
    void addMultipleCourses_shouldThrowIllegalArgumentException_whenCourseListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addMultipleCourses(null);
        });
    }

    @Test
    void addMultipleCourses_shouldNotThrowException_whenAddNewCourseThrowsException() {
        course = new Course();
        List<Course> courseList = new ArrayList<>();

        courseList.add(course);

        assertDoesNotThrow(() -> {
            courseDbManager.addMultipleCourses(courseList);
        });
    }

    @Test
    void addNewCourse__shouldAddCourse_whenAddingNewCourse() {

        courseDbManager = new CourseDbManagerImpl(dataSource);
        Course expectedCourse = courseDbManager.addNewCourse(course);

        Course actualCourse = findCourse(expectedCourse.getCourseId());

        assertEquals(expectedCourse, actualCourse);

        removeCourse();
    }

    private Course findCourse(int courseId) {
        Course actualCourse = new Course();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("SELECT * FROM school_schema.courses WHERE course_id = ?")) {

            preparedStatement.setInt(1, courseId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    actualCourse.setCourseId(resultSet.getInt("course_id"));
                    actualCourse.setName(resultSet.getString("course_name"));
                    actualCourse.setCourseDescription(resultSet.getString("course_description"));
                }

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actualCourse;
    }

    private void removeCourse() {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("DELETE FROM school_schema.courses WHERE course_name = ?")) {

            preparedStatement.setString(1, "very good course");
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void addNewCourse_shouldUpdateCourse_whenCourseIsValid() throws SQLException {

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        courseDbManager.addNewCourse(course);

        verify(mockConnection, times(1)).prepareStatement(
                "INSERT INTO school_schema.courses (course_name, course_description) VALUES (?,?)", 1);
        verify(mockPreparedStatement).setString(1, "very good course");
        verify(mockPreparedStatement).setString(2, "description of course");
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).getGeneratedKeys();
        verify(mockResultSet, times(1)).next();
        verify(mockResultSet, times(1)).getInt(1);
        verify(mockResultSet, times(1)).close();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();

    }

    @Test
    void addNewCourse_shouldLogException_whenUnableToCloseStatement() throws SQLException {

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        doThrow(SQLException.class).when(mockPreparedStatement).close();

        assertDoesNotThrow(() -> {
            courseDbManager.addNewCourse(course);
        });
    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenCourseIsInvalid() {
        Course invalidCourse = new Course();
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addNewCourse(invalidCourse);
        });

    }

    @Test
    void addNewCourse_shouldThrowIllegalArgumentException_whenCourseIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.addNewCourse(null);
        });

    }

    @Test
    void addNewCourse_shouldLogException_whenSQLExceptionThrown() throws SQLException {

        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        assertDoesNotThrow(() -> {
            courseDbManager.addNewCourse(course);
        });
    }

    @Test
    void getCourses_shouldReturnCorrectCourseList_whenDbConnectionValid() {
        List<Course> expectedCourseList = new ArrayList<>();

        Course mathematics = new Course();
        mathematics.setCourseId(1);
        mathematics.setName("Mathematics");
        expectedCourseList.add(mathematics);

        Course biology = new Course();
        biology.setCourseId(2);
        biology.setName("Biology");
        expectedCourseList.add(biology);

        Course chemistry = new Course();
        chemistry.setCourseId(3);
        chemistry.setName("Chemistry");
        expectedCourseList.add(chemistry);

        Course physics = new Course();
        physics.setCourseId(4);
        physics.setName("Physics");
        expectedCourseList.add(physics);

        Course computerScience = new Course();
        computerScience.setCourseId(5);
        computerScience.setName("Computer Science");
        expectedCourseList.add(computerScience);

        Course history = new Course();
        history.setCourseId(6);
        history.setName("History");
        expectedCourseList.add(history);

        Course literature = new Course();
        literature.setCourseId(7);
        literature.setName("Literature");
        expectedCourseList.add(literature);

        Course psychology = new Course();
        psychology.setCourseId(8);
        psychology.setName("Psychology");
        expectedCourseList.add(psychology);

        Course economics = new Course();
        economics.setCourseId(9);
        economics.setName("Economics");
        expectedCourseList.add(economics);

        Course philosophy = new Course();
        philosophy.setCourseId(10);
        philosophy.setName("Philosophy");
        expectedCourseList.add(philosophy);

        courseDbManager = new CourseDbManagerImpl(dataSource);
        List<Course> actualCourseList = courseDbManager.getCourses();

        assertEquals(10, actualCourseList.size());
        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void getCourses_shouldNotThrowException_whenDbConnectionThrowsException() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        assertDoesNotThrow(() -> {
            courseDbManager.getCourses();
        });
    }

    @Test
    void getCourses_shouldReturnEmptyCourseList_whenDbConnectionThrowsException() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        List<Course> actualCourseList = courseDbManager.getCourses();

        assertTrue(actualCourseList.isEmpty());
    }

    @Test
    void getCoursesForStudent_shouldReturnCorrectCoursesList_whenStudentExists() {
        List<Course> expectedCourseList = new ArrayList<>();

        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Mathematics");

        Course course2 = new Course();
        course2.setCourseId(2);
        course2.setName("Biology");

        Course course3 = new Course();
        course3.setCourseId(3);
        course3.setName("Chemistry");

        expectedCourseList.add(course1);
        expectedCourseList.add(course2);
        expectedCourseList.add(course3);

        StudentDbManagerImpl studentDbManager = new StudentDbManagerImpl(dataSource);

        Student preparedStudent = prepareStudentInDb();

        preparedStudent = studentDbManager.addNewStudent(preparedStudent);
        studentDbManager.assignStudentToCourses(preparedStudent);

        courseDbManager = new CourseDbManagerImpl(dataSource);

        List<Course> actualCourseList = courseDbManager.getCoursesForStudent(preparedStudent.getStudentId());

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());

        studentDbManager.deleteStudent(preparedStudent.getStudentId());
    }

    private Student prepareStudentInDb() {
        Student student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setGroupId(1);
        student.setCourseIdList(Arrays.asList(1, 2, 3));
        return student;
    }

}
