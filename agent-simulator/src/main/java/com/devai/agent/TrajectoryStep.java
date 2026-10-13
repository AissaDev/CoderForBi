package com.devai.agent;
/** Étape auditable d'une trajectoire agentique. */
public record TrajectoryStep(int sequence, String tool, ToolStatus status, String result) { }
