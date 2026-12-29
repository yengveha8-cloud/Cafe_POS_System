package service;

import dao.CategoryDAO;
import model.Category;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {

    private final CategoryDAO dao = new CategoryDAO();

    public List<Category> getAll() throws SQLException { return dao.getAll(); }

    public void add(String name) throws SQLException {
        dao.add(validName(name));
    }

    public void rename(int id, String name) throws SQLException {
        dao.update(id, validName(name));
    }

    public void delete(int id) throws SQLException { dao.delete(id); }

    private String validName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        return name.trim();
    }
}
