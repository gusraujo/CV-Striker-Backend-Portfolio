package com.gusgraujo.atsoptimizer.infrastructure.ai;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.StructuredPrompt;

public interface AiClient {
    String executeStructured(String input, StructuredPrompt prompt);
    String executeText(String systemPrompt, String userContent);
}
