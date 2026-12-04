package com.coderforbi.projection;

import com.coderforbi.projection.domain.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Fabrique partagée des scénarios de projection. */
public final class ProjectionFixtures {
    private ProjectionFixtures() { }

    /** Retourne un document Java et Markdown représentatif. */
    public static ProjectionSourceDocument source() {
        return new ProjectionSourceDocument(
                "KD-EMP", "KD-EMP:1", "coderforbi", "employee",
                Set.of("PROJECT:coderforbi"), "Gestion des employés",
                List.of(
                        new ProjectionSourceSection("S1", "MARKDOWN_SECTION",
                                "Désactivation", "Gestion / Désactivation",
                                "La règle BR-EMP-004 refuse une seconde désactivation.", 0,
                                Map.of("type", "MARKDOWN_SECTION")),
                        new ProjectionSourceSection("S2", "JAVA_METHOD",
                                "deactivate(String employeeId)",
                                "com.coderforbi.employee.EmployeeService#deactivate",
                                "public void deactivate(String employeeId)", 1,
                                Map.of("type", "JAVA_METHOD", "name", "deactivate"))
                ),
                Map.of("sourceType", "BUSINESS_RULE")
        );
    }
}
