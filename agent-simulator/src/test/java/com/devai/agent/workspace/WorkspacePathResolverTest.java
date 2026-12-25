package com.devai.agent.workspace;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkspacePathResolverTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void shouldResolveRelativePathInsideWorkspace() throws IOException {
        Path workspace = Files.createDirectory(temporaryDirectory.resolve("workspace"));
        WorkspacePathResolver resolver = new WorkspacePathResolver(workspace);

        assertEquals(workspace.resolve("src/main/App.java"),
                resolver.resolve("src/main/App.java"));
    }

    @Test
    void shouldRejectParentTraversal() throws IOException {
        WorkspacePathResolver resolver = new WorkspacePathResolver(
                Files.createDirectory(temporaryDirectory.resolve("workspace")));

        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("../outside.txt"));
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("src/../../outside.txt"));
    }

    @Test
    void shouldRejectAbsoluteAndDriveQualifiedPaths() throws IOException {
        WorkspacePathResolver resolver = new WorkspacePathResolver(
                Files.createDirectory(temporaryDirectory.resolve("workspace")));

        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("/etc/passwd"));
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("C:\\Windows\\system.ini"));
    }

    @Test
    void shouldRejectBlankAndWorkspaceRootPaths() throws IOException {
        WorkspacePathResolver resolver = new WorkspacePathResolver(
                Files.createDirectory(temporaryDirectory.resolve("workspace")));

        assertThrows(IllegalArgumentException.class, () -> resolver.resolve(" "));
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("."));
    }

    @Test
    void shouldRejectSymbolicLinkComponents() throws IOException {
        Path workspace = Files.createDirectory(temporaryDirectory.resolve("workspace"));
        Path outside = Files.createDirectory(temporaryDirectory.resolve("outside"));
        Path link = workspace.resolve("linked");
        try {
            Files.createSymbolicLink(link, outside);
        } catch (UnsupportedOperationException | IOException | SecurityException exception) {
            return; // Symlink creation may be unavailable on the current runner.
        }

        WorkspacePathResolver resolver = new WorkspacePathResolver(workspace);
        assertThrows(IllegalArgumentException.class, () -> resolver.resolve("linked/secret.txt"));
    }
}
