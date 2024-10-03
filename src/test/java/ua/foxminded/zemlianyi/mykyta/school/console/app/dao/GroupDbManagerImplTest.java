package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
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

    @Test
    void addNewGroup_shouldReturnCorrectGroup_whenCorrectInput() {
        Group inputGroup = new Group();
        inputGroup.setGroupName("AA-11");

        Group expectedGroup = new Group();
        expectedGroup.setGroupName("AA-11");
        expectedGroup.setGroupId(1);

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        keyHolder.getKeyList().add(Map.of("group_id", 1));

        when(mockJdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .thenAnswer(invocation -> {
                    KeyHolder providedKeyHolder = invocation.getArgument(1);
                    providedKeyHolder.getKeyList().add(Map.of("group_id", 1));
                    return 1;
                });

        Group actualGroup = groupDbManager.addNewGroup(inputGroup);

        assertEquals(expectedGroup, actualGroup);
    }

    @Test
    void addNewGroup_shouldReturnNull_whenErrorOccuresAddingNewCourse() {
        Group invalidGroup = new Group();

        when(mockJdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class))).thenReturn(0);

        Group updatedCourse = groupDbManager.addNewGroup(invalidGroup);

        assertNull(updatedCourse);
    }

}
