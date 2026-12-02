package com.gusgraujo.atsoptimizer.domain.candidate;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

@JsonDeserialize(using = LanguageDeserializer.class)
public record Language(String name, String level) {}
