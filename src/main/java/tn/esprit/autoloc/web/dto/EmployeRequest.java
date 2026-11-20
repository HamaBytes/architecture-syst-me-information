package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Employee;
import tn.esprit.autoloc.domain.RoleEmployee;

/** Employé imbriqué dans un {@link AgenceRequest}. */
public record EmployeRequest(String nom, String prenom, RoleEmployee role) {

    public Employee toEntity() {
        Employee employee = new Employee();
        employee.setNom(nom);
        employee.setPrenom(prenom);
        employee.setRole(role);
        return employee;
    }
}
