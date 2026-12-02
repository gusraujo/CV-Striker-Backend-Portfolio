package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class NerService {

    private static final Set<String> TECH_SKILLS = Set.of(
            "java", "python", "javascript", "typescript", "go", "rust", "c++", "c#", "kotlin", "swift", "ruby", "php", "scala",
            "react", "angular", "vue", "nextjs", "spring", "spring boot", "django", "fastapi", "express", "nestjs", "laravel",
            "postgresql", "mysql", "mongodb", "redis", "elasticsearch", "firebase", "supabase", "dynamodb",
            "docker", "kubernetes", "terraform", "ansible", "jenkins", "github actions", "gitlab ci",
            "aws", "gcp", "azure", "cloud run", "lambda", "s3", "ec2",
            "rest", "graphql", "grpc", "websocket", "kafka", "rabbitmq", "sqs",
            "git", "linux", "bash", "sql", "html", "css", "tailwind", "figma",
            "machine learning", "deep learning", "pytorch", "tensorflow", "scikit-learn", "pandas", "numpy",
            "microservices", "ddd", "tdd", "agile", "scrum", "devops", "ci/cd"
    );

    private static final Set<String> SOFT_SKILLS = Set.of(
            "liderança", "comunicação", "trabalho em equipe", "resolução de problemas", "proatividade",
            "adaptabilidade", "criatividade", "gestão de tempo", "pensamento crítico", "colaboração",
            "leadership", "communication", "teamwork", "problem solving", "proactive",
            "adaptability", "creativity", "time management", "critical thinking", "collaboration"
    );

    public record ExtractedEntities(
            List<String> techSkills,
            List<String> softSkills
    ) {}

    public ExtractedEntities extract(String text) {
        if (text == null || text.isBlank()) return new ExtractedEntities(List.of(), List.of());
        String lower = text.toLowerCase(Locale.ROOT);

        List<String> tech = TECH_SKILLS.stream()
                .filter(skill -> containsSkill(lower, skill))
                .sorted()
                .toList();

        List<String> soft = SOFT_SKILLS.stream()
                .filter(skill -> containsSkill(lower, skill))
                .sorted()
                .toList();

        return new ExtractedEntities(tech, soft);
    }

    private boolean containsSkill(String text, String skill) {
        if (skill.contains(" ")) {
            return text.contains(skill);
        }
        String escaped = Pattern.quote(skill);
        return Pattern.compile("\\b" + escaped + "\\b", Pattern.CASE_INSENSITIVE).matcher(text).find();
    }
}
