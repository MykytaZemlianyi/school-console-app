package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Main;

@Transactional
@Testcontainers
@SpringBootTest(classes = { Main.class })
@ActiveProfiles("test")
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class GroupDaoImplDbIntegrationTest {

    @Autowired
    GroupDao groupDao;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @Test
    void findAll_shouldReturnCorrectStudentCount_whenStudentCountIsMaxNumberOfStudentsInGroups() {

        Group group1 = new Group();
        group1.setGroupId(1);
        group1.setName("AA-11");
        Group group2 = new Group();
        group2.setGroupId(2);
        group2.setName("BB-22");

        List<Group> expectedGroupList = new ArrayList<>();
        expectedGroupList.add(group1);
        expectedGroupList.add(group2);

        List<Group> actualGroupList = groupDao.findAll();

        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void addNew_shouldAddNewGroup_whenGroupIsValid() {
        Group newGroup = new Group();
        newGroup.setName("CC-33");
        Group expectedGroup = groupDao.save(newGroup);

        Group actualGroup = groupDao.findById(expectedGroup.getGroupId()).get();

        assertEquals(expectedGroup, actualGroup);

    }

    @Test
    void findById_shouldReturnCorrectGroup_whenGroupExists() {
        Group expectedGroup = new Group();
        expectedGroup.setGroupId(1);
        expectedGroup.setName("AA-11");

        Group actualGroup = groupDao.findById(1).get();

        assertEquals(expectedGroup, actualGroup);
    }

    @Test
    void findById_shouldReturnOptionalEmpty_whenGroupDoesntExist() {
        assertTrue(groupDao.findById(123).isEmpty());
    }
}
