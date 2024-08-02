package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.formula1reports.main.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.choices.ChoiceOptionBase;

public class Screen {
    List<ChoiceOptionBase<?>> choiceList;
    List<String> startScreen;

    public Screen(List<ChoiceOptionBase<?>> choiceList) {
        this.choiceList = choiceList;

        this.startScreen = createStartScreen();
    }

    public List<String> getStartScreen() {
        return startScreen;
    }

    public List<ChoiceOptionBase<?>> getChoiceList() {
        return choiceList;
    }

    private List<String> createStartScreen() {
        List<String> lines = new ArrayList<>();

        for (int i = 0; i < choiceList.size(); i++) {
            ChoiceOptionBase<?> choice = choiceList.get(i);
            StringBuilder builder = new StringBuilder();
            builder.append(i);
            builder.append(calculateSpacesForIndexColumn(i));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(choice.getName());

            lines.add(builder.toString());
        }

        return lines;
    }

    private String calculateSpacesForIndexColumn(int i) {
        int spacesAmount = Constants.INDEX_COLUMN_WIDTH - String.valueOf(i).length();
        StringBuilder builder = new StringBuilder();
        for (int j = 0; j < spacesAmount; j++) {
            builder.append(Constants.SPACE);
        }
        return builder.toString();
    }
}
