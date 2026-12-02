package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.application.port.SkillOrganizationPort;
import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.AiServiceClient;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiOrganizeSkillsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiOrganizeSkillsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class AiServiceSkillOrganizationAdapter implements SkillOrganizationPort {

    private static final Logger log = LoggerFactory.getLogger(AiServiceSkillOrganizationAdapter.class);
    static final String ORGANIZE_PATH = "/ai/skills/organize";

    private final AiServiceClient client;

    public AiServiceSkillOrganizationAdapter(AiServiceClient client) {
        this.client = client;
    }

    @Override
    public List<SkillGroup> organize(List<String> skills, String context, String userId) {
        String requestId = UUID.randomUUID().toString();
        AiOrganizeSkillsRequest request = new AiOrganizeSkillsRequest(requestId, userId, skills, context);
        AiOrganizeSkillsResponse response = client.post(ORGANIZE_PATH, request, AiOrganizeSkillsResponse.class);

        if (response == null || response.groups() == null) {
            log.warn("skill-organize: empty response requestId={}", requestId);
            return List.of(new SkillGroup(UUID.randomUUID().toString(), "Técnicas", skills));
        }

        log.info("skill-organize: requestId={} groups={}", requestId, response.groups().size());
        return response.groups().stream()
                .filter(g -> g.skills() != null && !g.skills().isEmpty())
                .map(g -> new SkillGroup(UUID.randomUUID().toString(), g.name(), g.skills()))
                .toList();
    }
}
