package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRankingPort;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CvProfileRankResult;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiRankCvProfileRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiRankFocusRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiRankProfilesRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiRankProfilesResponse;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiRankResumeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiResumeRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiServiceCvProfileRankingAdapter implements CvProfileRankingPort {

    private static final String PATH = "/ai/rank/rank-profiles";

    private final AiServiceClient client;
    private final ResumeVariantMapper resumeMapper;

    @Override
    public List<CvProfileRankResult> rank(String jobDescription, List<CvProfile> profiles) {
        AiRankProfilesResponse response = client.post(
            PATH,
            new AiRankProfilesRequest(jobDescription, profiles.stream().map(this::toRequest).toList()),
            AiRankProfilesResponse.class
        );
        if (response == null || response.scores() == null) {
            throw new IllegalStateException("AI Service returned an empty CV profile ranking");
        }

        Map<String, CvProfile> profilesById = profiles.stream()
            .collect(Collectors.toMap(CvProfile::id, Function.identity()));

        List<CvProfileRankResult> results = response.scores().stream()
            .filter(score -> profilesById.containsKey(score.cvProfileId()))
            .map(score -> {
                CvProfile profile = profilesById.get(score.cvProfileId());
                return new CvProfileRankResult(
                    score.cvProfileId(),
                    profile.name(),
                    profile.targetRole(),
                    Math.clamp(score.score(), 0, 100),
                    safeList(score.matchedKeywords()),
                    safeList(score.missingKeywords()),
                    score.boostApplied(),
                    score.explanation()
                );
            })
            .toList();
        Set<String> rankedIds = results.stream().map(CvProfileRankResult::cvProfileId).collect(Collectors.toSet());
        if (results.size() != profiles.size() || !rankedIds.equals(profilesById.keySet())) {
            throw new IllegalStateException("AI Service returned an incomplete CV profile ranking");
        }
        return results;
    }

    private AiRankCvProfileRequest toRequest(CvProfile profile) {
        ResumeVariantData data = profile.resumeData();
        AiResumeRequest resume = data == null
            ? new AiResumeRequest(profile.id(), profile.userId(), "", null, List.of(), List.of(), List.of(), List.of(), List.of())
            : resumeMapper.toAiRequest(data, profile.userId());
        return new AiRankCvProfileRequest(
            profile.id(),
            new AiRankResumeRequest(
                profile.id(),
                profile.userId(),
                resume.fullName(),
                resume.professionalSummary(),
                resume.workExperiences(),
                resume.education(),
                resume.skills(),
                resume.certifications(),
                resume.languages(),
                null
            ),
            new AiRankFocusRequest(
                safeList(profile.priorityKeywords()),
                profile.targetRole(),
                profile.area(),
                profile.seniority()
            )
        );
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : values;
    }
}
