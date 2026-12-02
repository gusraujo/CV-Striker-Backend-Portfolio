package com.gusgraujo.atsoptimizer.infrastructure.ai.schema;

import java.util.Map;

class SchemaHelper {

    static Map<String, Object> string() {
        return Map.of("type", "string");
    }

    static Map<String, Object> integer() {
        return Map.of("type", "integer");
    }

    static Map<String, Object> stringArray() {
        return Map.of("type", "array", "items", Map.of("type", "string"));
    }

    static Map<String, Object> booleanType() {
        return Map.of("type", "boolean");
    }
}
