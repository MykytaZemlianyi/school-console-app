package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

class GenericChoiceOption<I, O> extends ChoiceOption<I, O> implements ChoiceOptionBase<I, O> {
    public GenericChoiceOption(String name, ChoiceFunction<I, O> function) {
        super(name, function);
    }

    @Override
    public O getResponse(I input) {
        return super.getResponse(input);
    }
}
