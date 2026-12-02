package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

public record ExtractedJobDataResponse(CompanyDto company,
                                       RoleDto role,
                                       RequirementDto requirements,
                                       EvaluationCriteriaDto evaluationCriteria) {

}
