package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

public interface DbManager {
    void executeSqlBatchStatements(List<String> queryList);

    Integer getRowCount();

}
