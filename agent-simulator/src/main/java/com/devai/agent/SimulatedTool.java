package com.devai.agent;
/** Outil simulé retournant un résultat prédéfini. */
public record SimulatedTool(String name, ToolResult result) implements AgentTool {
    /** {@inheritDoc} */
    @Override public ToolResult execute() { return result; }
}
