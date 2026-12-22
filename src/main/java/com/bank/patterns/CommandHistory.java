package com.bank.patterns;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Invoker managing Undo and Redo stacks for executed {@link BankCommand}s (Command Pattern).
 */
public final class CommandHistory {

    private final Deque<BankCommand> undoStack = new ArrayDeque<>();
    private final Deque<BankCommand> redoStack = new ArrayDeque<>();

    public void execute(BankCommand command) {
        Objects.requireNonNull(command, "Command must not be null");
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    public Optional<BankCommand> undo() {
        if (undoStack.isEmpty()) {
            return Optional.empty();
        }
        BankCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        return Optional.of(command);
    }

    public Optional<BankCommand> redo() {
        if (redoStack.isEmpty()) {
            return Optional.empty();
        }
        BankCommand command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        return Optional.of(command);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public Optional<String> peekUndoDescription() {
        return undoStack.isEmpty() ? Optional.empty() : Optional.of(undoStack.peek().getDescription());
    }

    public Optional<String> peekRedoDescription() {
        return redoStack.isEmpty() ? Optional.empty() : Optional.of(redoStack.peek().getDescription());
    }

    public List<String> getUndoHistoryDescriptions() {
        List<String> list = new ArrayList<>();
        for (BankCommand cmd : undoStack) {
            list.add(cmd.getDescription());
        }
        return list;
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
