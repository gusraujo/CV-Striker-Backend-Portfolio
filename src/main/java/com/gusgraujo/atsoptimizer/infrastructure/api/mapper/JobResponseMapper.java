package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.ExtractedJobDataResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface JobResponseMapper {

    ExtractedJobDataResponse toResponse(Job job);
}