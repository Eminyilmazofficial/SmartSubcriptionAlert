package com.subalert.core.dataaccess.concretes;

import com.subalert.core.dataaccess.abstracts.AbstractFileRepository;
import com.subalert.core.exceptions.EntityNotFoundException;
import com.subalert.entities.concretes.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * File repository implementation for {@link Category} entities.
 *
 * <p>Stores one category per line in the order:{@code id|name|description|monthlyBudgetLimit}.
 * All lookups, duplicate checks,updates, and deletions match records by {@code id} rather than
 * {@link Category#equals(Object)} .
 */
public class FileCategoryRepository extends AbstractFileRepository<Category> {

    /**
     * Number of serialized fields expected in each category record line.
     */
    private static final int FIELD_COUNT = 4;

    /**
     * Constructs a file repository for categories.
     * <p>
     * Path validation and {@link java.nio.file.Path} conversion are delegated
     * to {@link AbstractFileRepository}.
     *
     * @param filePath path to the text file used for category storage.
     */
    public FileCategoryRepository(String filePath) {
        super(filePath);
    }

    /**
     * Saves a new category to the file.
     *
     * @param entity the category to save
     * @return the saved category
     * @throws IllegalArgumentException if {@code entity} is null or a category with the same id already exists.
     */

    @Override
    public Category save(Category entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }

        List<Category> categories = findAll();
        for (Category existing : categories) {
            if (existing.getId() == entity.getId()) {
                throw new IllegalArgumentException("Category already exists with id: " + entity.getId());
            }
        }

        categories.add(entity);
        writeAll(categories);
        return entity;
    }

    /**
     * Finds a category by its unique identifier.
     *
     * @param id the category id to search for
     * @return the matching {@link Category}, or {@code null} if not found
     */

    @Override
    public Category findById(int id) {
        for (Category category : findAll()) {
            if (category.getId() == id) {
                return category;
            }
        }
        return null;
    }

    /**
     * Deletes the category with the given id if it exists.
     *
     * The backing file is rewritten only when a matching record is removed.
     *
     * @param id the id of the category to delete
     * @return {@code true} if a category was deleted, or {@code false} if no matching id was found
     */

    @Override
    public boolean deleteById(int id) {
        List<Category> categories = findAll();
        boolean removed = categories.removeIf(category -> category.getId() == id);
        if (!removed) {
            return false;
        }
        writeAll(categories);
        return true;
    }

    /**
     * Retrieves all categories stored in the file.
     *
     * @return a list of all {@link Category} records, or an empty list if the file has no records.
     */

    @Override
    public List<Category> findAll() {
        List<String> lines = readLines();
        List<Category> categories = new ArrayList<>(lines.size());
        for (String line : lines) {
            categories.add(fromLine(line));
        }
        return categories;
    }

    /**
     * Replaces the existing category matching {@code entity.getId()}.
     *
     * @param entity the updated category data
     * @return the updated category
     * @throws IllegalArgumentException if {@code entity} is null
     * @throws EntityNotFoundException  if no category with the given id exists
     */

    @Override
    public Category update(Category entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }

        List<Category> categories = findAll();
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == entity.getId()) {
                categories.set(i, entity);
                writeAll(categories);
                return entity;
            }
        }

        throw new EntityNotFoundException("Category not found with id: " + entity.getId());
    }

    /**
     * Serializes and overwrites the backing file with the provided categories.
     *
     * @param categories the full list of categories to persist
     */

    private void writeAll(List<Category> categories) {
        List<String> lines = new ArrayList<>(categories.size());
        for (Category category : categories) {
            lines.add(toLine(category));
        }
        writeLines(lines);
    }

    /**
     * Serializes a single {@link Category} into a delimited record line.
     *
     * Uses {@link String#valueOf(double)} to avoid locale dependent decimal
     * separators. A {@code null} description is serialized as an empty field.
     *
     * @param category the category to serialize
     * @return the serialized line representation
     * @throws IllegalArgumentException if {@code category} is null
     */

    private String toLine(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }

        return joinFields(
                String.valueOf(category.getId()),
                category.getName(),
                category.getDescription(),
                String.valueOf(category.getMonthlyBudgetLimit())
        );
    }

    /**
     * Deserializes a single record line into a {@link Category} .
     *
     * A previously {@code null} description is restored as an empty string.
     * Field value constraints are enforced by the {@link Category} constructor.
     *
     * @param line the delimited line read from the file
     * @return the reconstructed {@link Category}
     * @throws IllegalArgumentException if the field count does not match
     * {@link #FIELD_COUNT} or numeric fields cannot be parsed
     */

    private Category fromLine(String line) {
        List<String> fields = splitLine(line);
        if (fields.size() != FIELD_COUNT) {
            throw new IllegalArgumentException(
                    "Expected " + FIELD_COUNT + " fields, but got " + fields.size() + "."
            );
        }

        String name = fields.get(1);
        String description = fields.get(2);

        try {
            int id = Integer.parseInt(fields.get(0));
            double monthlyBudgetLimit = Double.parseDouble(fields.get(3));
            return new Category(id, name, description, monthlyBudgetLimit);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value in category line: " + line, e);
        }
    }
}