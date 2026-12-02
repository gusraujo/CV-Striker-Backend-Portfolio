package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.match.CategoryScore;
import com.gusgraujo.atsoptimizer.domain.match.ContentQualityScore;
import com.gusgraujo.atsoptimizer.domain.match.ImprovementOpportunity;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.RagMetadata;
import com.gusgraujo.atsoptimizer.domain.match.ScoreBreakdown;
import com.gusgraujo.atsoptimizer.domain.match.SemanticMatchResult;
import com.gusgraujo.atsoptimizer.domain.match.SemanticSkillMatch;
import com.gusgraujo.atsoptimizer.domain.match.SeniorityMatchScore;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.CategoryScoreResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ContentQualityResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ImprovementOpportunityResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchHistorySummaryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchRecordResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.RagMetadataResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ScoreBreakdownResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.SemanticMatchResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.SemanticSkillMatchResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.SeniorityMatchResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MatchRecordResponseMapper {

    public MatchRecordResponse toResponse(MatchRecord record) {
        return toResponse(record, false);
    }

    public MatchRecordResponse toResponse(MatchRecord record, boolean cached) {
        return new MatchRecordResponse(
                record.id(),
                record.candidateId(),
                record.resumeId(),
                record.cvProfileId(),
                record.jobTitle(),
                record.companyName(),
                record.status(),
                record.createdAt(),
                record.updatedAt(),
                toMatchResponse(record.result()),
                cached,
                cached ? record.id() : null,
                record.keywordsAdded()
        );
    }

    public MatchHistorySummaryResponse toSummary(MatchRecord record) {
        return new MatchHistorySummaryResponse(
                record.id(),
                record.candidateId(),
                record.resumeId(),
                record.cvProfileId(),
                record.jobTitle(),
                record.companyName(),
                record.result().overallScore(),
                record.result().atsScore(),
                record.status(),
                record.createdAt(),
                record.updatedAt()
        );
    }

    public List<MatchHistorySummaryResponse> toSummaryList(List<MatchRecord> records) {
        return records.stream().map(this::toSummary).toList();
    }

    private MatchResponse toMatchResponse(MatchResult result) {
        return new MatchResponse(
                result.overallScore(),
                result.atsScore(),
                toCategory(result.skills()),
                toCategory(result.experience()),
                toCategory(result.education()),
                toCategory(result.languages()),
                toCategory(result.mustHave()),
                result.dealBreakers(),
                result.suggestions(),
                result.verdict(),
                result.keywordGaps(),
                result.parseabilityScore(),
                result.completenessScore(),
                toContentQuality(result.contentQuality()),
                toSeniorityMatch(result.seniorityMatch()),
                toSemanticMatch(result.semanticMatch()),
                toScoreBreakdown(result.scoreBreakdown()),
                result.scoreDrivers(),
                result.blockingReasons(),
                result.analysisConfidence(),
                toImprovements(result.improvementOpportunities()),
                result.executiveDiagnosis(),
                result.recruiterSummary(),
                result.atsReading(),
                toRagMetadata(result.ragMetadata())
        );
    }

    private RagMetadataResponse toRagMetadata(RagMetadata metadata) {
        RagMetadata value = metadata == null ? RagMetadata.empty() : metadata;
        return new RagMetadataResponse(
                value.used(),
                value.collections(),
                value.sources(),
                value.retrievedChunks(),
                value.retrievalLatencyMs(),
                value.embeddingModel()
        );
    }


    private CategoryScoreResponse toCategory(CategoryScore score) {
        if (score == null) {
            return new CategoryScoreResponse(0, List.of(), List.of());
        }
        return new CategoryScoreResponse(score.score(), score.matched(), score.missing());
    }

    private ContentQualityResponse toContentQuality(ContentQualityScore contentQuality) {
        if (contentQuality == null) {
            return new ContentQualityResponse(0, false, false, List.of());
        }
        return new ContentQualityResponse(
                contentQuality.score(),
                contentQuality.hasQuantifiedAchievements(),
                contentQuality.usesActionVerbs(),
                contentQuality.improvements()
        );
    }

    private SeniorityMatchResponse toSeniorityMatch(SeniorityMatchScore seniorityMatch) {
        if (seniorityMatch == null) {
            return new SeniorityMatchResponse(0, 0, 0, "");
        }
        return new SeniorityMatchResponse(
                seniorityMatch.score(),
                seniorityMatch.requiredYears(),
                seniorityMatch.estimatedYears(),
                seniorityMatch.level()
        );
    }

    private List<ImprovementOpportunityResponse> toImprovements(List<ImprovementOpportunity> list) {
        if (list == null || list.isEmpty()) return List.of();
        return list.stream()
                .map(o -> new ImprovementOpportunityResponse(
                        o.title(),
                        o.description(),
                        o.impact(),
                        o.category(),
                        o.priority(),
                        o.confidence(),
                        o.reason(),
                        o.evidence()
                ))
                .toList();
    }

    private SemanticMatchResponse toSemanticMatch(SemanticMatchResult semanticMatch) {
        if (semanticMatch == null) return null;
        List<SemanticSkillMatchResponse> matched = semanticMatch.matchedSkills().stream()
                .map(m -> new SemanticSkillMatchResponse(m.cvSkill(), m.jobRequirement(), m.similarity(), m.isExactMatch()))
                .toList();
        return new SemanticMatchResponse(
                semanticMatch.skillsSemanticScore(),
                semanticMatch.experienceSemanticScore(),
                semanticMatch.educationSemanticScore(),
                matched,
                semanticMatch.unmatchedRequiredSkills(),
                semanticMatch.unmatchedNiceToHave()
        );
    }

    private ScoreBreakdownResponse toScoreBreakdown(ScoreBreakdown breakdown) {
        if (breakdown == null) return null;
        return new ScoreBreakdownResponse(
                breakdown.atsScore(),
                breakdown.qualityScore(),
                breakdown.experienceScore(),
                breakdown.keywordsFound(),
                breakdown.totalKeywords(),
                breakdown.matchedKeywords(),
                breakdown.missingKeywords(),
                breakdown.achievementRatio(),
                breakdown.actionVerbRatio(),
                breakdown.parseabilityScore(),
                breakdown.completenessScore(),
                breakdown.seniorityAlignment(),
                breakdown.totalExperienceMonths(),
                breakdown.requiredExperienceMonths(),
                breakdown.extractedTechSkills(),
                breakdown.extractedSoftSkills(),
                breakdown.penaltyFactor(),
                breakdown.penaltyReason(),
                breakdown.achievementExamples(),
                breakdown.missingActionVerbExamples(),
                breakdown.detectedSections(),
                breakdown.missingSections(),
                breakdown.weakSections()
        );
    }
}
