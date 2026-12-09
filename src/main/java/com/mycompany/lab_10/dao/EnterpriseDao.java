package com.mycompany.lab_10.dao;

import com.mycompany.lab_10.model.Enterprise;
import com.mycompany.lab_10.model.EnterpriseType;
import java.util.List;
import java.util.Optional;

/**
 * Data access for enterprises.
 *
 * @author syedahmed
 * @version 1.0
 */
public interface EnterpriseDao {
    /** @param e enterprise without id @return saved enterprise */
    Enterprise insert(Enterprise e);

    /** @param id key @return the enterprise if present */
    Optional<Enterprise> findById(long id);

    /** @param type enterprise type @return all enterprises of that type */
    List<Enterprise> findByType(EnterpriseType type);
}
