package org.example.service;

import org.example.model.Author;
import org.example.repository.AuthorRepository;

import java.sql.SQLException;
import java.util.List;

public class AuthorService {
    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    public List<Author> getAll() throws SQLException { return repository.findAll(); }
    public void add(Author a) throws SQLException { repository.insert(a); }
    public void edit(Author a) throws SQLException { repository.update(a); }
    public void remove(int id) throws SQLException { repository.remove(id); }

    /** Бұл аты бар автор бұрыннан бар ма (excludeId — өзгертіліп жатқан автордың өзін есептемеу үшін). */
    public boolean nameExists(String name, int excludeId) throws SQLException {
        for (Author a : repository.findAll()) {
            if (a.getId() != excludeId && a.getFullName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
