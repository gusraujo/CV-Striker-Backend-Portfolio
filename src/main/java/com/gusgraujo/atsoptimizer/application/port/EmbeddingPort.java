package com.gusgraujo.atsoptimizer.application.port;

import java.util.List;

public interface EmbeddingPort {
    List<Double> embed(String text);

    default String modelId() {
        return getClass().getSimpleName();
    }
}
