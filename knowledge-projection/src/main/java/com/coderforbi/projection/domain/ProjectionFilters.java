package com.coderforbi.projection.domain;

import java.util.Set;

/** Filtres communs aux moteurs de recherche reconstruisibles. */
public record ProjectionFilters(
        String project,
        String domain,
        Set<String> grantedPermissions,
        Set<String> sectionTypes
) {
    /** Normalise les collections facultatives. */
    public ProjectionFilters {
        grantedPermissions = grantedPermissions == null ? Set.of() : Set.copyOf(grantedPermissions);
        sectionTypes = sectionTypes == null ? Set.of() : Set.copyOf(sectionTypes);
    }

    /** Retourne des filtres sans restriction explicite. */
    public static ProjectionFilters none() {
        return new ProjectionFilters(null, null, Set.of(), Set.of());
    }
}
