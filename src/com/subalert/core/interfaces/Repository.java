package com.subalert.core.interfaces;


import com.subalert.core.exceptions.EntityNotFoundException;

import java.util.List;

public interface Repository<T extends Identifiable> {
    /**
     * Saving the entity
     *
     * @param entity the entity to save; must not be null
     * @return the saved entity (never null)
     * @throws IllegalArgumentException if entity is null
     *
     */

    T save(T entity);

    /**
     * Finds the entity by id.
     *
     * @param id the entity's id.
     * @return the matching entity, or null if not found.
     *
     */

    T findById(int id);

    /**
     * Deleting entity by id
     *
     * @param id the entity's id.
     * @return true if the entity was deleted , false if no matching entity was found
     *
     */

    boolean deleteById(int id);

    /**
     * Listing the entities
     *
     * @return a list of all entities (never null); returns an empty list if none exist.
     *
     */
    List<T> findAll();

    /**
     * Updating entity
     *
     * @param entity the entity to update; must not be null
     * @return the updated entity (never null).
     * @throws IllegalArgumentException if entity is null
     * @throws EntityNotFoundException if no entity with the given id exists
     **/
    T update(T entity);

}
