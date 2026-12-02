package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.CandidateExtractionResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CandidateResponseMapper {

    @Mapping(target = "cvParseabilityHints", ignore = true)
    CandidateExtractionResponse toResponse(Candidate candidate);

    LanguageResponse toResponse(Language language);

}
