package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Role;
import com.mycompany.lab_10.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Data access for user accounts.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface UserDao {
    /** @param u user without id @return saved user */
    User insert(User u);

    /** @param u changed user */
    void update(User u);

    /** @param id key @return the user if present */
    Optional<User> findById(long id);

    /** @param email email, case-insensitive @return the user if present */
    Optional<User> findByEmail(String email);

    /** @param enterpriseId enterprise @return its users */
    List<User> findByEnterprise(long enterpriseId);

    /** @param role role @return users with that role */
    List<User> findByRole(Role role);
}
