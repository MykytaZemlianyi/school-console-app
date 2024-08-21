package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;

class CourseDbManagerImplTest {

    CourseDbManagerImpl courseDbManager;

    DataSource mockDataSource;
    Connection mockConnection;
    Statement mockStatement;

    PreparedStatement mockPreparedStatement;

    Course mockCourse;

    ResultSet mockResultSet;

    @BeforeEach
    void setUp() throws Exception {
        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        mockCourse = mock(Course.class);

        courseDbManager = new CourseDbManagerImpl(mockDataSource);

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString());
        lenient().doReturn(mockStatement).when(mockConnection).createStatement();

    }

    @Test
    void fillCourseTableFromCourseList_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = new Course();
        course1.setName("Math");

        Course course2 = new Course();
        course2.setName("Biology");

        List<Course> groupList = Arrays.asList(course1, course2);

        CourseDbManagerImpl coursedbManagerSpy = spy(courseDbManager);

        doReturn(course1).when(coursedbManagerSpy).addNewCourse(course1);
        doReturn(course2).when(coursedbManagerSpy).addNewCourse(course2);

        coursedbManagerSpy.fillCourseTableFromCourseList(groupList);

        verify(coursedbManagerSpy, times(1)).addNewCourse(course1);
        verify(coursedbManagerSpy, times(1)).addNewCourse(course2);
        verify(coursedbManagerSpy, times(2)).addNewCourse(any(Course.class));
    }

    @Test
    void fillCourseTableFromCourseList_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.fillCourseTableFromCourseList(emptyStudentList);
        });
    }

    @Test
    void fillCourseTableFromCourseList_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            courseDbManager.fillCourseTableFromCourseList(null);
        });
    }

    @Test
    void addNewCourse_shouldUpdateCourse_whenCourseIsValid() throws SQLException {
        when(mockCourse.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        courseDbManager.addNewCourse(mockCourse);

        verify(mockCourse, times(1)).verify();
        verify(mockConnection, times(1)).prepareStatement(
                eq("INSERT INTO school_schema.courses (course_name, course_description) VALUES (?,?)"), eq(1));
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
        when(mockCourse.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        courseDbManager.addNewCourse(mockCourse);
        verify(mockPreparedStatement, times(1)).close();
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
        when(mockCourse.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        courseDbManager.addNewCourse(mockCourse);

        verify(mockConnection, never()).prepareStatement(anyString());
    }

}
