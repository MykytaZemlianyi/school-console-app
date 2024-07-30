package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

class ChoiceOption<I, O> {
    private String name;
    private ChoiceFunction<I, O> function;

    public ChoiceOption(String name, ChoiceFunction<I, O> function) {
        this.name = name;
        this.function = function;
    }

    public String getName() {
        return name;
    }

    public O getResponse(I input) {
        return function.execute(input);
    }
}
