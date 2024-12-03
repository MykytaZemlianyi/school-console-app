package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import static org.junit.Assert.assertNotEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.junit.jupiter.Testcontainers;

import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Main;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.DbManager;

@Testcontainers
@SpringBootTest(classes = { Main.class })
@ActiveProfiles("test")
@ComponentScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = { "/sql/clear_tables.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class DataProviderIntegrationalTest {
    @Autowired
    DataProviderImpl dataProvider;
    @Autowired
    DbManager dbManager;

    List<String> firstNames = new ArrayList<>();
    List<String> lastNames = new ArrayList<>();
    List<String> courseNames = new ArrayList<>();

    @BeforeEach
    void setUp() {
        firstNames.add("James");
        firstNames.add("Michael");
        firstNames.add("Robert");

        lastNames.add("Smith");
        lastNames.add("Johnson");
        lastNames.add("Williams");

        courseNames.add("Mathematics");
        courseNames.add("Biology");
        courseNames.add("Chemistry");
    }

    @Test
    void generateAndPushToDb_shouldPopulateDatabase_whenInputCorrect() {
        dataProvider.generateAndPushToDB(firstNames, lastNames, courseNames, 5, 5);
        assertNotEquals(0, dbManager.getRowCount());
    }

}
