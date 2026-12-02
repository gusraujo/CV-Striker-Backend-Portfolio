package com.gusgraujo.atsoptimizer.domain.candidate;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;

public class LanguageDeserializer extends StdDeserializer<Language> {

    public LanguageDeserializer() {
        super(Language.class);
    }

    @Override
    public Language deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        // Legacy format: plain string e.g. "Inglês - C1 fluente"
        if (p.currentToken() == JsonToken.VALUE_STRING) {
            return new Language(p.getText(), null);
        }

        // New format: {"name": "...", "level": "..."}
        String name = null;
        String level = null;
        while (p.nextToken() != JsonToken.END_OBJECT) {
            String fieldName = p.getCurrentName();
            p.nextToken();
            if ("name".equals(fieldName)) {
                name = p.getText();
            } else if ("level".equals(fieldName)) {
                level = p.getText();
            }
        }
        return new Language(name, level);
    }
}
