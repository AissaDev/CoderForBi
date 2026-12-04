package com.coderforbi.employee;

import java.util.Objects;

@Service
public final class EmployeeService {

    @Transactional
    public void deactivate(String employeeId) {
        Objects.requireNonNull(employeeId);
    }
}
