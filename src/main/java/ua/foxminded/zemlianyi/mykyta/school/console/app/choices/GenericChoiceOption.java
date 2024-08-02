package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

class GenericChoiceOption<O> extends ChoiceOption<O> implements ChoiceOptionBase<O> {
    public GenericChoiceOption(String name, ChoiceFunction<O> function) {
        super(name, function);
    }

}
