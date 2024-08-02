package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

class ChoiceOption<O> {
    private String name;
    private ChoiceFunction<O> function;

    public ChoiceOption(String name, ChoiceFunction<O> function) {
        this.name = name;
        this.function = function;
    }

    public String getName() {
        return name;
    }

    public O getResponse() {
        return function.execute();
    }

    public ChoiceFunction<O> getFunction() {
        return function;
    }
}
