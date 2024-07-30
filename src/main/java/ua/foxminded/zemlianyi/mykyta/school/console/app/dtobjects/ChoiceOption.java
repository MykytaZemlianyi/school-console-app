package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.List;

public class ChoiceOption<I> {
    private String name;
    private ChoiceFunction<I> function;
    private I input;

    public ChoiceOption(String name, ChoiceFunction<I> function, I input) {
        this.name = name;
        this.function = function;
        this.input = input;
    }

    public String getName() {
        return name;
    }

    public List<String> getResponse() {
        return function.execute(input);
    }
}
