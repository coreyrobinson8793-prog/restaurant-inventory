/*
 * AUTHOR: Corey Robinson
 * PURPOSE: Handles the logic on the categories screen.
 * DATE: 12/19/26
 */
package com.coreyrobinson.inventory.controller;

import java.sql.SQLException;
import java.util.List;

import com.coreyrobinson.inventory.model.Category;
import com.coreyrobinson.inventory.service.CategoryService;
import com.coreyrobinson.inventory.util.ConfirmDialog;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;

public class CategoriesController {

	@FXML private TextField categoryField;
	@FXML private TextField descriptionField;
	@FXML private Label messageLabel;
	@FXML private TableView<Category> categoriesTable;
	@FXML private TableColumn<Category, String> categoryNameColumn;
	@FXML private TableColumn<Category, String> descriptionColumn;
	@FXML private TableColumn<Category, String> activeColumn;
	@FXML private TableColumn<Category, Void> actionsColumn;
	private CategoryService categoryService = new CategoryService();
	private ObservableList<Category> categoriesList = FXCollections.observableArrayList();

	@FXML
	public void initialize() {
		categoryNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCategoryName()));
		categoryNameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
		categoryNameColumn.setOnEditCommit(event -> {
			Category category = event.getRowValue();
			String newName = event.getNewValue();
			try {
				categoryService.updateCat(category.getCategoryId(), newName);
				showSuccess("Category updated successfully.");
			} catch (IllegalArgumentException e) {
				showError(e.getMessage());
			} catch (SQLException e) {
				showError("Error updating category: " + e.getMessage());
			}
			loadCategories();
		});
		descriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));
		activeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isActive() ? "Yes" : "No"));
		actionsColumn.setCellFactory(column -> new TableCell<Category, Void>() {
			private final Button toggleButton = new Button();
			{
				toggleButton.getStyleClass().add("action-button");
				toggleButton.setOnAction(event -> {
					Category category = getTableView().getItems().get(getIndex());
					handleToggleActive(category);
				});
			}
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
					setGraphic(null);
				} else {
					Category category = getTableView().getItems().get(getIndex());
					toggleButton.setText(category.isActive() ? "Deactivate" : "Activate");
					setGraphic(toggleButton);
				}
			}
		});
		categoriesTable.setItems(categoriesList);
		loadCategories();
	}

	/**
	 * Handles the toggle active/inactive action for a category.
	 *
	 * @param category The category to toggle.
	 */
	private void handleToggleActive(Category category) {
		boolean newStatus = !category.isActive();
		if (!newStatus && !ConfirmDialog.confirm("Deactivate Category",
				"Deactivate category '" + category.getCategoryName() + "'?")) {
			return;
		}
		try {
			categoryService.setCategoryActive(category.getCategoryId(), newStatus);
			showSuccess("Category '" + category.getCategoryName() + "' "
					+ (newStatus ? "activated." : "deactivated."));
			loadCategories();
		} catch (IllegalArgumentException e) {
			showError(e.getMessage());
		} catch (SQLException e) {
			showError("Could not update category: " + e.getMessage());
		}
	}
	
	@FXML
	private void handleAddCategory() {
		String categoryName = categoryField.getText();
		String description = descriptionField.getText();
		try {
			categoryService.addCat(categoryName, description);
			showSuccess("Category '" + categoryName + "' added.");
			categoryField.clear();
			descriptionField.clear();
			loadCategories();
		} catch (IllegalArgumentException e) {
			showError(e.getMessage());
		} catch (SQLException e) {
			showError("Could not add category: " + e.getMessage());
		}
	}

	/**
	 * Loads all categories from the database and updates the categories list.
	 */
	private void loadCategories() {
		try {
			List<Category> categories = categoryService.findAllCategories();
			categoriesList.setAll(categories);
		} catch (SQLException e) {
			showError("Error loading categories: " + e.getMessage());
		}

	}

	private void showSuccess(String message) {
		messageLabel.setText(message);
		messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: green;");
	}

	private void showError(String message) {
		messageLabel.setText(message);
		messageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: red;");
	}

}
