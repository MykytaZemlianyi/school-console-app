package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DbManagerImpl implements DbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(DbManagerImpl.class.getName());

    public DbManagerImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void executeSqlBatchStatements(List<String> queryList) {
        if (queryList == null) {
            logger.error("query list is null");
            throw new IllegalArgumentException("query list should not be null");
        }
        if (queryList.isEmpty()) {
            logger.warn("DB didn't update - query list is empty");
            return;
        }

        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {

            queryList.stream().forEach(query -> {
                logger.debug("Executing statement - {}", query);
                try {
                    statement.addBatch(query);
                } catch (SQLException e) {
                    logger.error("error when adding to batch statement -{}", e);
                }
            });

            statement.executeBatch();

        } catch (SQLException e) {
            logger.error("There was an error connecting to the database", e);
        }

    }

    public static void verifyList(List<?> list, String listName) {
        if (list == null || list.isEmpty()) {
            logger.error("{} is null or empty", listName);
            throw new IllegalArgumentException(listName + "list is null or empty");
        }
    }

}
