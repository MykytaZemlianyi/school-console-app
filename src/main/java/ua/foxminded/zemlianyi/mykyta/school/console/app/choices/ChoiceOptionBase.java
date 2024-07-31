package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

public interface ChoiceOptionBase<I, O> {
    String getName();

    O getResponse(I input);
}
