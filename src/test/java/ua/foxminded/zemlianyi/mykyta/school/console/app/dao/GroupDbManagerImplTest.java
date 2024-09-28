package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.KeyHolder;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.GroupMapper;

class GroupDbManagerImplTest {

    @Mock
    JdbcTemplate mockJdbcTemplate = mock(JdbcTemplate.class);
    @Autowired
    GroupMapper groupMapper;
    GroupDbManagerImpl groupDbManager = new GroupDbManagerImpl(mockJdbcTemplate, groupMapper);

    Group group;

    @BeforeEach
    void setUp() {
    }

    @Test
    void addNewCourse_shouldReturnNull_whenErrorOccuresAddingNewCourse() {
        Group invalidGroup = new Group();

        when(mockJdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class))).thenReturn(0);

        Group updatedCourse = groupDbManager.addNewGroup(invalidGroup);

        assertNull(updatedCourse);
    }

}
