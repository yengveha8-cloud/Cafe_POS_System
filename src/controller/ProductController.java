package controller;

import model.Category;
import service.CategoryService;
import service.ProductService;
import util.ImageUtil;
import view.ProductPanel;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

/** Connects ProductPanel (view) to ProductService / CategoryService. */
public class ProductController {

    private interface DbAction { void run() throws SQLException; }

    private final ProductPanel view;
    private final ProductService products = new ProductService();
    private final CategoryService categories = new CategoryService();

    public ProductController(ProductPanel view) {
        this.view = view;

        view.addSearchListener(e -> refreshProducts());
        view.addShowAllListener(e -> { view.clearSearch(); refreshProducts(); });
        view.addClearListener(e -> view.clearForm());
        view.addChooseImageListener(e -> chooseImage());
        view.addAddListener(e -> addProduct());
        view.addUpdateListener(e -> updateProduct());
        view.addDeleteListener(e -> deleteProduct());
        view.addAddCategoryListener(e -> addCategory());
        view.addRenameCategoryListener(e -> renameCategory());
        view.addDeleteCategoryListener(e -> deleteCategory());

        refreshAll();
    }

    private void refreshProducts() {
        execute(() -> view.setProducts(products.search(view.getSearchText())));
    }

    private void refreshAll() {
        execute(() -> {
            view.setCategories(categories.getAll());
            view.setProducts(products.search(view.getSearchText()));
        });
    }

    private void addProduct() {
        execute(() -> {
            products.add(view.getProductName(), view.getPriceText(), view.getSelectedCategoryId(), view.getImageName());
            view.clearForm();
            view.setProducts(products.search(view.getSearchText()));
        });
    }

    private void updateProduct() {
        int id = view.getSelectedProductId();
        if (id < 0) { view.showError("Select a product in the table first."); return; }
        execute(() -> {
            products.update(id, view.getProductName(), view.getPriceText(), view.getSelectedCategoryId(), view.getImageName());
            view.clearForm();
            view.setProducts(products.search(view.getSearchText()));
        });
    }

    private void deleteProduct() {
        int id = view.getSelectedProductId();
        if (id < 0) { view.showError("Select a product in the table first."); return; }
        if (!view.confirm("Delete this product?")) return;
        execute(() -> {
            products.delete(id);
            view.clearForm();
            view.setProducts(products.search(view.getSearchText()));
        });
    }

    /** Copies the chosen picture into the images folder and shows it in the form. */
    private void chooseImage() {
        File file = view.chooseImageFile();
        if (file == null) return;
        try {
            view.setImageName(ImageUtil.saveImage(file));
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        } catch (IOException ex) {
            view.showError("Could not copy the image: " + ex.getMessage());
        }
    }

    private void addCategory() {
        String name = view.prompt("New category name:", "");
        if (name == null) return;
        execute(() -> { categories.add(name); refreshAllNow(); });
    }

    private void renameCategory() {
        Category c = view.getSelectedCategory();
        if (c.getCategoryId() == 0) { view.showError("Choose a category in the Category box first."); return; }
        String name = view.prompt("Rename category:", c.getCategoryName());
        if (name == null) return;
        execute(() -> { categories.rename(c.getCategoryId(), name); refreshAllNow(); });
    }

    private void deleteCategory() {
        Category c = view.getSelectedCategory();
        if (c.getCategoryId() == 0) { view.showError("Choose a category in the Category box first."); return; }
        if (!view.confirm("Delete category \"" + c.getCategoryName() + "\"?\nIts products will have no category.")) return;
        execute(() -> { categories.delete(c.getCategoryId()); refreshAllNow(); });
    }

    private void refreshAllNow() throws SQLException {
        view.setCategories(categories.getAll());
        view.setProducts(products.search(view.getSearchText()));
    }

    /** Runs an action and turns exceptions into friendly messages. */
    private void execute(DbAction action) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        } catch (SQLException ex) {
            view.showError("Database error: " + ex.getMessage());
        }
    }
}