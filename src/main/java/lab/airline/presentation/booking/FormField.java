package lab.airline.presentation.booking;

import java.util.function.Consumer;

/** Участник формы. Пользовательское изменение передаётся посреднику. */
public final class FormField<T> {
    private final Consumer<T> changed;
    private T value;

    FormField(T initial, Consumer<T> changed) {
        value = initial;
        this.changed = changed;
    }

    public T value() {
        return value;
    }

    public void edit(T value) {
        display(value);
        changed.accept(value);
    }

    void display(T value) {
        this.value = value;
    }
}
