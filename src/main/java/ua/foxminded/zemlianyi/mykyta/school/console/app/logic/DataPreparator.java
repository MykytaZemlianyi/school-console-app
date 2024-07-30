package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;

public class DataPreparator {

    public List<String> prepareGroupList(List<Group> groupList) {
        List<String> lines = new ArrayList<>();
        lines.add("Group | students");
        for (Group group : groupList) {
            StringBuilder builder = new StringBuilder();
            builder.append(group.getName());
            builder.append(Constants.SPACE);
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(group.getStudentCount());
            lines.add(builder.toString());
        }
        return lines;
    }

}
