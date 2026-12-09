package com.mycompany.lab_10.model;

/**
 * The agency or a partner clinic.
 *
 * @param id      primary key
 * @param name    display name
 * @param type    agency or clinic
 * @param address street address, may be empty
 * @author syedahmed
 * @version 1.0
 */
public record Enterprise(long id, String name, EnterpriseType type, String address) {
}
