package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;

public class ResponseService {
    InputReader inputReader;
    DbManager dbManager;

    public ResponseService(InputReader inputReader, DbManager dbManager) {
        this.inputReader = inputReader;
        this.dbManager = dbManager;
    }

    public List<Group> findGroupWithLessOrEqualStudent() {
        System.out.print("Please enter the maximum number of students for the group: ");
        int userResponse = inputReader.readUserInteger();
        return dbManager.findGroupsWithStudentCount(userResponse);
    }
}
