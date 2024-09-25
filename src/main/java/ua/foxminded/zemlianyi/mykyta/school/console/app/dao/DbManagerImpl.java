package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Component
public class DbManagerImpl implements DbManager {
    private static Logger logger = LogManager.getLogger(DbManagerImpl.class.getName());

    private final JdbcTemplate jdbcTemplate;

    public DbManagerImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
@Override
    public void executeSqlBatchStatements(List<String> queryList) {
        if (queryList == null) {
            logger.error("query list is null");
            throw new IllegalArgumentException("query list should not be null");
        }
        if (queryList.isEmpty()) {
            logger.warn("DB didn't update - query list is empty");
            return;
        }

        queryList.stream().forEach(jdbcTemplate::update);
    }
@Override
    public Integer getRowCount() {
        return jdbcTemplate.queryForObject(Constants.GET_ROW_COUNT_FROM_ALL_TABLES, Integer.class);
    }
}
