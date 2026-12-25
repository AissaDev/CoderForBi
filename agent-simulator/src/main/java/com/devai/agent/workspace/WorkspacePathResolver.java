package com.devai.agent.workspace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Resolves untrusted relative paths inside a pre-existing workspace directory.
 *
 * <p>This class is a path-validation boundary, not an operating-system sandbox.
 * Callers must still use least-privilege process isolation and avoid time-of-check /
 * time-of-use races when opening files.</p>
 */
public final class WorkspacePathResolver {

    private final Path workspaceRoot;

    /**
     * Creates a resolver rooted at an existing directory and canonicalizes it.
     *
     * @param workspaceRoot existing workspace directory
     * @throws IOException if the root cannot be resolved
     */
    public WorkspacePathResolver(Path workspaceRoot) throws IOException {
        Objects.requireNonNull(workspaceRoot, "Le répertoire de travail est obligatoire");
        Path realRoot = workspaceRoot.toRealPath();
        if (!Files.isDirectory(realRoot)) {
            throw new IllegalArgumentException("Le répertoire de travail doit être un dossier");
        }
        this.workspaceRoot = realRoot;
    }

    /**
     * Resolves a relative path while rejecting traversal and symlink escapes.
     *
     * <p>Existing path components are canonicalized and checked against the
     * workspace root. Symbolic links are rejected even when they currently point
     * inside the workspace, keeping the boundary intentionally strict.</p>
     *
     * @param untrustedPath untrusted relative path supplied by a caller or agent
     * @return normalized absolute path contained by the workspace
     * @throws IOException if an existing component cannot be resolved
     * @throws IllegalArgumentException if the path is invalid or escapes the root
     */
    public Path resolve(String untrustedPath) throws IOException {
        if (untrustedPath == null || untrustedPath.isBlank()) {
            throw new IllegalArgumentException("Le chemin relatif est obligatoire");
        }
        if (untrustedPath.indexOf('\\0') >= 0
                || untrustedPath.startsWith("/")
                || untrustedPath.startsWith("\\\\")
                || untrustedPath.matches("^[A-Za-z]:.*")) {
            throw new IllegalArgumentException("Le chemin doit être relatif au workspace");
        }

        final Path relative;
        try {
            relative = Path.of(untrustedPath);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Le chemin fourni est invalide", exception);
        }
        if (relative.isAbsolute()) {
            throw new IllegalArgumentException("Le chemin doit être relatif au workspace");
        }

        Path normalized = relative.normalize();
        if (normalized.toString().isBlank() || normalized.startsWith("..")) {
            throw new IllegalArgumentException("Le chemin sort du workspace");
        }

        Path candidate = workspaceRoot.resolve(normalized).normalize();
        if (!candidate.startsWith(workspaceRoot) || candidate.equals(workspaceRoot)) {
            throw new IllegalArgumentException("Le chemin sort du workspace");
        }

        Path current = workspaceRoot;
        for (Path component : normalized) {
            current = current.resolve(component);
            if (Files.isSymbolicLink(current)) {
                throw new IllegalArgumentException("Les liens symboliques sont interdits dans le workspace");
            }
            if (Files.exists(current, LinkOption.NOFOLLOW_LINKS)) {
                Path realComponent = current.toRealPath();
                if (!realComponent.startsWith(workspaceRoot)) {
                    throw new IllegalArgumentException("Le chemin sort du workspace");
                }
            }
        }
        return candidate;
    }

    /** Returns the canonical workspace root. */
    public Path workspaceRoot() {
        return workspaceRoot;
    }
}
