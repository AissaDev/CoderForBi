package com.devai.agent;
/** Capacité invocable par le moteur agentique. */
public interface AgentTool {
    /** Retourne le nom stable de l'outil. */ String name();
    /** Exécute l'outil. */ ToolResult execute();
}
