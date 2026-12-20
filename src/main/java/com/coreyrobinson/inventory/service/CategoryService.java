/*
 * AUTHOR: Corey Robinson
 * PURPOSE: Handles the operations for a category.
 * DATE: 12/19/2026
 */
package com.coreyrobinson.inventory.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.coreyrobinson.inventory.dao.CategoryDAO;
import com.coreyrobinson.inventory.model.Category;

public class CategoryService {

	private final CategoryDAO catDao = new CategoryDAO();

	/**
	 * Finds all categories in the database.
	 * @return	A list of all categories.
	 * @throws SQLException	Error from the database.
	 */
	public List<Category> findAllCategories() throws SQLException {
		return catDao.findAll();
	}
	
	/**
	 * Finds active categories in the database.
	 * @return A list of active categories.
	 * @throws SQLException	Error from the database.
	 */
	public List<Category> findAllActiveCategories() throws SQLException {
		return catDao.findAllActive();
	}
	
	/**
	 * Activates or deactivates a category in the database.
	 * @param catId The category's I.D.
	 * @param active The new active status for the category.
	 * @return The updated category.
	 * @throws SQLException	Error from the database.
	 * @throws IllegalArgumentException Cannot change the active status of the default category; Cannot set the active status to the current status.
	 */
	public Category setCategoryActive(int catId, boolean active) throws SQLException {
		if (catId == 1) {
			throw new IllegalArgumentException("Cannot change the active status of the default category");
		}
		Category cat = catDao.findById(catId).orElseThrow(() -> new IllegalArgumentException("Category with ID " + catId + " does not exist"));
		if (cat.isActive() == active) {
			throw new IllegalArgumentException("Category with ID " + catId + " is already " + (active ? "active" : "inactive"));
		}
		cat.setActive(active);
		return catDao.save(cat);
	}

	/**
	 * Adds a new category to the database.
	 * @param catName	The name of the category.
	 * @param catDescription	The description of the category.
	 * @return	The added category.
	 * @throws SQLException	Error from the database.
	 * @throws IllegalArgumentException If the category name is empty, already exists, or exceeds 50 characters; If the category description exceeds 255 characters.
	 */
	public Category addCat(String catName, String catDescription) throws SQLException {
		if (catName == null || catName.isBlank()) {
			throw new IllegalArgumentException("Category name cannot be empty");
		}
		catName = catName.trim();
		if (catName.length() > 50) {
			throw new IllegalArgumentException("Category name cannot exceed 50 characters");
		}
		if (catDao.findByName(catName).isPresent()) {
			throw new IllegalArgumentException("Category name '" + catName + "' already exists");
		}
		if (catDescription != null && catDescription.isBlank()) {
			catDescription = null;
		}
		if (catDescription != null && catDescription.length() > 255) {
			throw new IllegalArgumentException("Category description cannot exceed 255 characters");
		}
		Category cat = new Category(catName, catDescription);
		return catDao.save(cat);
	}

	/**
	 * Updates a categories name in the database.
	 * @param catId	The categories I.D.
	 * @param newName	The new name for the category.
	 * @return	The updated category.
	 * @throws SQLException	Error from the database.
	 * @throws IllegalArgumentException If the new name is empty,already exists, or exceeds 50 characters.
	 */
	public Category updateCat(int catId, String newName) throws SQLException {
		if (catId == 1) {
			throw new IllegalArgumentException("Cannot update the default category");
		}
		if (newName == null || newName.isBlank()) {
			throw new IllegalArgumentException("Category name cannot be empty");
		}
		newName = newName.trim();
		if (newName.length() > 50) {
			throw new IllegalArgumentException("Category name cannot exceed 50 characters");
		}
		Optional<Category> existingCat = catDao.findByName(newName);
		if (existingCat.isPresent() && existingCat.get().getCategoryId() != catId) {
			throw new IllegalArgumentException("Category name '" + newName + "' already exists");
		}
		Category cat = catDao.findById(catId).orElseThrow(() -> new IllegalArgumentException("Category with ID " + catId + " not found"));
		cat.setCategoryName(newName);
		return catDao.save(cat);
	}
}
