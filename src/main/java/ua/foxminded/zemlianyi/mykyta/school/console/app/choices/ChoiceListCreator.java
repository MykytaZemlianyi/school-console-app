package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ResponseService;

public class ChoiceListCreator {

    public List<ChoiceOptionBase<?>> createChoiceList(ResponseService responseService) {
        List<ChoiceOptionBase<?>> choiceList = new ArrayList<>();

        ChoiceOptionBase<List<Group>> choice1 = new GenericChoiceOption<>(
                "Find all groups with less or equal students’ number",
                responseService::findGroupWithLessOrEqualStudent);
        choiceList.add(choice1);

        return choiceList;
    }
}
