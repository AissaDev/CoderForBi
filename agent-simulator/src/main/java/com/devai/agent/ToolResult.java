package com.devai.agent;
/** Résultat structuré d'un outil. */
public record ToolResult(ToolStatus status, String summary) {
    /** Produit un résultat réussi. */
    public static ToolResult success(String summary) { return new ToolResult(ToolStatus.SUCCEEDED, summary); }
    /** Produit un résultat en échec. */
    public static ToolResult failure(String summary) { return new ToolResult(ToolStatus.FAILED, summary); }
}
