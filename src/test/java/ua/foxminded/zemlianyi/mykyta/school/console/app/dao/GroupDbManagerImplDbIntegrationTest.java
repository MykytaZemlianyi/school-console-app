package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;

@Testcontainers
@DataJdbcTest
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class GroupDbManagerImplDbIntegrationTest {

    @Autowired
    GroupDbManagerImpl groupDbManager;

    @Autowired
    JdbcTemplate jdbcTemplate;

    Group group;

    @BeforeEach
    void setUp() {

        group = new Group();
        group.setGroupId(1);
        group.setGroupName("AA-11");
        Set<Integer> studentIds = new HashSet<>();
        studentIds.add(1);
        studentIds.add(2);
        studentIds.add(3);
        group.setStudentIds(studentIds);

    }

    @Test
    void findGroupsWithStudentCount_shouldReturnCorrectStudentCount_whenStudentCountIsMaxNumberOfStudentsInGroups() {
        int expectedGroupCount = 2;

        List<Group> actualGroupList = groupDbManager.findGroupsWithStudentCount(3);

        int actualGroupCount = actualGroupList.size();

        assertEquals(expectedGroupCount, actualGroupCount);
    }

    @Test
    void findGroupsWithStudentCount_shouldReturnCorrectStudentCount_whenStudentCountIsLessThanStudentsNumberInSomeGroups() {
        int expectedGroupCount = 1;

        List<Group> actualGroupList = groupDbManager.findGroupsWithStudentCount(1);

        int actualGroupCount = actualGroupList.size();

        assertEquals(expectedGroupCount, actualGroupCount);
    }

    @Test
    void addNewGroup_shouldAddNewGroup_whenGroupIsValid() {
        group.setStudentIds(new HashSet<>());

        Group expectedGroup = groupDbManager.addNewGroup(group);

        Group actualGroup = findGroup(expectedGroup.getGroupId());

        assertEquals(expectedGroup, actualGroup);

    }

    private Group findGroup(int groupId) {
        String sql = "SELECT * From school_schema.groups Where group_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Group actualGroup = new Group();
            actualGroup.setGroupId(rs.getInt("group_id"));
            actualGroup.setGroupName(rs.getString("group_name"));
            return actualGroup;
        }, groupId).get(0);
    }

}
