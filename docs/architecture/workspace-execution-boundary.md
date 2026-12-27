# Workspace execution boundary

The agent runtime must treat every path originating from a task, model response, tool argument or repository file as untrusted input.

## Path resolution

`WorkspacePathResolver` provides a first validation boundary:

- canonicalizes an existing workspace root;
- accepts relative paths only;
- rejects absolute paths, drive-qualified paths and parent traversal;
- rejects symbolic-link components and verifies existing components remain under the canonical root;
- refuses the workspace root itself as a file target.

This utility is deliberately strict. A rejected symlink is not followed, even if its current target appears to be inside the workspace.

## Important limitation

Path validation alone is **not a filesystem sandbox**. It does not eliminate time-of-check/time-of-use races between validation and a later open, and it does not constrain subprocesses. File tools must open files using race-resistant APIs where available, avoid following links, enforce file-size limits, and run with OS-level least privilege. Build/test execution must use an isolated process or container with a fixed working directory, bounded time and resource limits, sanitized environment, and no credentials by default.

## Required gates before production use

1. Keep file access read-only by default; require explicit policy for writes.
2. Restrict writes to approved workspace paths and emit a reviewable diff.
3. Do not expose arbitrary shell commands as an agent tool.
4. Use an allowlist of build/test commands and arguments.
5. Capture exit code and bounded stdout/stderr as validation evidence.
6. Require human approval for network, Git push, merge, deployment, and other external side effects.
