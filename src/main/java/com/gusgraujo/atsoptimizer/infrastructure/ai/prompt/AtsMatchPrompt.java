package com.gusgraujo.atsoptimizer.infrastructure.ai.prompt;

import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.skills.*;
import com.gusgraujo.atsoptimizer.infrastructure.ai.schema.AtsMatchSchemaFactory;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AtsMatchPrompt implements StructuredPrompt {

    private final PromptLoader promptLoader;
    private final IndustryContextSkill industryContext;
    private final TechSynonymsSkill techSynonyms;
    private final RedFlagsSkill redFlags;
    private final SenioritySkill seniority;

    public AtsMatchPrompt(PromptLoader promptLoader,
                          IndustryContextSkill industryContext,
                          TechSynonymsSkill techSynonyms,
                          RedFlagsSkill redFlags,
                          SenioritySkill seniority) {
        this.promptLoader = promptLoader;
        this.industryContext = industryContext;
        this.techSynonyms = techSynonyms;
        this.redFlags = redFlags;
        this.seniority = seniority;
    }

    @Override
    public List<PromptSkill> skills() {
        return List.of(industryContext, techSynonyms, redFlags, seniority);
    }

    @Override
    public String systemPrompt() {
        return promptLoader.load("ats-match-system");
    }

    @Override
    public String userPrompt(String input) {
        return promptLoader.load("ats-match-user") + input;
    }

    @Override
    public String schemaName() {
        return "ats_match_schema";
    }

    @Override
    public Map<String, Object> schema() {
        return AtsMatchSchemaFactory.build();
    }

    public String nlpContext(NlpEnrichment enrichment) {
        double quantifiedRatio = enrichment.achievements().ratio();
        double actionVerbRatio = enrichment.actionVerbs().ratio();
        int contentQualityScore = (int) Math.round(quantifiedRatio * 50 + actionVerbRatio * 50);
        boolean hasQuantified = enrichment.achievements().quantifiedBullets() >= 2;
        boolean usesActionVerbs = actionVerbRatio >= 0.70;

        return String.format("""
                PRÉ-COMPUTADO (use estes valores — não recalcule):
                - Tempo total de experiência: %d anos (%d meses)
                - Achievements quantificados: %.0f%% dos bullets (%d/%d)
                - Action verbs: %.0f%% dos bullets (%d/%d)
                - parseabilityScore: %d
                - completenessScore: %d
                - contentQuality.score: %d
                - contentQuality.hasQuantifiedAchievements: %b
                - contentQuality.usesActionVerbs: %b""",
                enrichment.experienceSummary().totalYears(),
                enrichment.experienceSummary().totalMonths(),
                quantifiedRatio * 100,
                enrichment.achievements().quantifiedBullets(),
                enrichment.achievements().totalBullets(),
                actionVerbRatio * 100,
                enrichment.actionVerbs().verbStartingBullets(),
                enrichment.actionVerbs().totalBullets(),
                enrichment.parseabilityScore(),
                enrichment.completenessScore(),
                contentQualityScore,
                hasQuantified,
                usesActionVerbs);
    }
}
