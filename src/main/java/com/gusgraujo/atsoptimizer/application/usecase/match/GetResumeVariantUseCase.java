package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.CandidateNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetResumeVariantUseCase {

    private final ResumeVariantRepositoryPort variantRepository;
    private final CandidateRepositoryPort candidateRepository;
    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeRepositoryPort resumeRepository;
    private final UserProfileRepositoryPort userProfileRepository;

    public record Result(ResumeVariant variant, PersonalInfo personalInfo) {}

    @Transactional
    public Result execute(String matchId) {
        Candidate candidate;
        ResumeVariant variant = variantRepository.findByMatchId(matchId).orElse(null);

        if (variant == null) {
            variant = createVariantFromMatch(matchId);
            if (variant.candidateId() == null) {
                PersonalInfo personalInfo = resolvePersonalInfoFromMatch(matchId);
                return new Result(variant, personalInfo);
            }
            final ResumeVariant createdVariant = variant;
            candidate = candidateRepository.findById(createdVariant.candidateId())
                    .orElseThrow(() -> new CandidateNotFoundException(createdVariant.candidateId()));
        } else {
            // Fluxo novo (Resume-based): candidateId é null
            if (variant.candidateId() == null) {
                PersonalInfo personalInfo = resolvePersonalInfoFromMatch(matchId);
                return new Result(variant, personalInfo);
            }

            final ResumeVariant existingVariant = variant;
            candidate = candidateRepository.findById(existingVariant.candidateId())
                    .orElseThrow(() -> new CandidateNotFoundException(existingVariant.candidateId()));

            // Heal corrupted variants: if candidate has experiences but variant doesn't, regenerate.
            boolean variantMissingExperiences = variant.data().experiences() == null
                    || variant.data().experiences().isEmpty();
            boolean candidateHasExperiences = candidate.experiences() != null
                    && !candidate.experiences().isEmpty();

            if (variantMissingExperiences && candidateHasExperiences) {
                ResumeVariantData healed = new ResumeVariantData(
                        variant.data().summary() != null ? variant.data().summary() : candidate.summary(),
                        variant.data().skills() != null ? variant.data().skills() : candidate.skills(),
                        candidate.experiences(),
                        variant.data().education() != null ? variant.data().education() : candidate.education(),
                        variant.data().certifications() != null ? variant.data().certifications() : candidate.certifications(),
                        variant.data().awards() != null ? variant.data().awards() : candidate.awards(),
                        variant.data().languages() != null ? variant.data().languages() : candidate.languages(),
                        variant.data().projects() != null ? variant.data().projects() : candidate.projects()
                );
                variant = variantRepository.update(new ResumeVariant(
                        variant.id(), variant.matchId(), variant.candidateId(), healed,
                        variant.improvedData(), variant.improvedAt(), variant.createdAt(), variant.updatedAt()
                ));
            }
        }

        return new Result(variant, candidate.personalInfo());
    }

    private PersonalInfo resolvePersonalInfoFromMatch(String matchId) {
        var matchRecord = matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));
        if (matchRecord.resumeId() == null) {
            return new PersonalInfo(null, null, null, null, null, null);
        }
        Resume resume = resumeRepository.findById(matchRecord.resumeId())
                .orElse(null);
        if (resume == null) {
            return new PersonalInfo(null, null, null, null, null, null);
        }
        UserProfile profile = userProfileRepository.findByUserId(resume.userId()).orElse(null);
        if (profile == null) {
            return new PersonalInfo(null, null, null, null, null, null);
        }
        String location = profile.city() != null && profile.state() != null
                ? profile.city() + ", " + profile.state()
                : profile.city() != null ? profile.city() : profile.state();
        return new PersonalInfo(profile.name(), profile.email(), profile.phone(),
                location, profile.linkedin(), profile.github());
    }

    private ResumeVariant createVariantFromMatch(String matchId) {
        var matchRecord = matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));

        if (matchRecord.candidateId() == null) {
            // Fluxo Resume-based: cria variant vazia vinculada ao match
            ResumeVariantData empty = new ResumeVariantData(null, null, null, null, null, null, null, null);
            return variantRepository.save(new ResumeVariant(null, matchId, null, empty, null, null, null, null));
        }

        Candidate candidate = candidateRepository.findById(matchRecord.candidateId())
                .orElseThrow(() -> new CandidateNotFoundException(matchRecord.candidateId()));

        ResumeVariantData data = new ResumeVariantData(
                candidate.summary(),
                candidate.skills(),
                candidate.experiences(),
                candidate.education(),
                candidate.certifications(),
                candidate.awards(),
                candidate.languages(),
                candidate.projects()
        );

        return variantRepository.save(new ResumeVariant(null, matchId, candidate.id(), data, null, null, null, null));
    }
}
