package ua.edu.fczi.ticketbooking.memento;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import ua.edu.fczi.ticketbooking.repository.SystemRepository;

/** Записує та відновлює знімок сховища через стандартну серіалізацію Java. */
public final class MementoCaretaker {

    public void save(SystemRepository.RepositoryMemento memento, Path file) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(file))) {
            output.writeObject(memento);
        }
    }

    public SystemRepository.RepositoryMemento load(Path file) throws IOException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            Object obj = input.readObject();
            return (SystemRepository.RepositoryMemento) obj;
        } catch (ClassNotFoundException exception) {
            throw new UncheckedIOException(new IOException("Пошкоджений файл стану", exception));
        }
    }
}
