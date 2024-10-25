package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import jakarta.persistence.EntityManagerFactory;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Main;

@Testcontainers
@SpringBootTest(classes = { Main.class })
@ActiveProfiles("test")
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql",
        "/sql/sample_data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class GroupDbManagerImplDbIntegrationTest {

    @Autowired
    GroupDbManagerImpl groupDbManager;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16.0");

    @BeforeEach
    void setUp() {

    }

    @Test
    void getGroupTable_shouldReturnCorrectStudentCount_whenStudentCountIsMaxNumberOfStudentsInGroups() {

        Group group1 = new Group();
        group1.setGroupId(1);
        group1.setGroupName("AA-11");
        Group group2 = new Group();
        group2.setGroupId(2);
        group2.setGroupName("BB-22");

        List<Group> expectedGroupList = new ArrayList<>();
        expectedGroupList.add(group1);
        expectedGroupList.add(group2);

        List<Group> actualGroupList = groupDbManager.getGroupTable();

        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void addNewGroup_shouldAddNewGroup_whenGroupIsValid() {
        Group newGroup = new Group();
        newGroup.setGroupName("CC-33");
        Group expectedGroup = groupDbManager.addNewGroup(newGroup);

        Group actualGroup = findGroup(expectedGroup.getGroupId());

        assertEquals(expectedGroup, actualGroup);

    }

    private Group findGroup(int groupId) {
        return entityManagerFactory.createEntityManager().find(Group.class, groupId);
    }

}
