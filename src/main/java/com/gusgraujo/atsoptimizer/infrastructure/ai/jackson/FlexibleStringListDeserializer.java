package com.gusgraujo.atsoptimizer.infrastructure.ai.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Deserializer defensivo para {@code List<String>}.
 *
 * <p>O Gemini ocasionalmente retorna objetos JSON onde o schema espera strings simples:
 * <pre>
 *   "matched": [{"skill": "Java", "confidence": 0.9}]   // em vez de ["Java"]
 *   "dealBreakers": [{"issue": "...", "severity": "high"}]
 * </pre>
 *
 * <p>Estratégia:
 * <ul>
 *   <li>Token {@code VALUE_STRING} → usa o valor diretamente.</li>
 *   <li>Token {@code START_OBJECT} → extrai o primeiro campo com valor string não-nulo.</li>
 *   <li>Qualquer outra coisa (null, número, array aninhado) → ignora o elemento.</li>
 *   <li>Token raiz não é {@code START_ARRAY} → retorna lista vazia.</li>
 * </ul>
 */
public class FlexibleStringListDeserializer extends StdDeserializer<List<String>> {

    public FlexibleStringListDeserializer() {
        super(List.class);
    }

    @Override
    public List<String> deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        if (p.currentToken() != JsonToken.START_ARRAY) {
            p.skipChildren();
            return List.of();
        }

        List<String> result = new ArrayList<>();
        while (p.nextToken() != JsonToken.END_ARRAY) {
            String value = extractString(p);
            if (value != null && !value.isBlank()) {
                result.add(value);
            }
        }
        return List.copyOf(result);
    }

    private String extractString(JsonParser p) throws IOException {
        return switch (p.currentToken()) {
            case VALUE_STRING -> p.getText();
            case VALUE_NULL -> null;
            case START_OBJECT -> extractFirstStringField(p);
            default -> {
                p.skipChildren();
                yield null;
            }
        };
    }

    /**
     * Percorre o objeto e retorna o valor do primeiro campo que for string não-nulo.
     * Todos os outros campos são consumidos para manter o parser em estado consistente.
     */
    private String extractFirstStringField(JsonParser p) throws IOException {
        String firstValue = null;
        while (p.nextToken() != JsonToken.END_OBJECT) {
            if (p.currentToken() == JsonToken.FIELD_NAME) {
                p.nextToken();
                if (firstValue == null && p.currentToken() == JsonToken.VALUE_STRING) {
                    firstValue = p.getText();
                } else {
                    p.skipChildren();
                }
            }
        }
        return firstValue;
    }
}
