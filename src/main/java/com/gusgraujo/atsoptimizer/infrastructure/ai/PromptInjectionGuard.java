package com.gusgraujo.atsoptimizer.infrastructure.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Sanitizes free-text inputs before they are sent to the LLM.
 *
 * Defends against prompt injection: attempts to override system instructions,
 * change the model's persona, or leak the system prompt via crafted user input.
 *
 * Strategy: replace detected injection patterns with [REDACTED] so the LLM
 * still receives a well-formed input but the injected instruction is neutralized.
 * Does NOT silently drop content — the model can still process the legitimate
 * parts of the text around the injection attempt.
 */
@Component
public class PromptInjectionGuard {

    private static final Logger log = LoggerFactory.getLogger(PromptInjectionGuard.class);

    /** Hard cap on characters sent to the LLM. A real job posting is rarely > 8k chars. */
    public static final int MAX_INPUT_CHARS = 12_000;

    private static final List<Pattern> INJECTION_PATTERNS = List.of(

        // Classic "ignore instructions" family
        Pattern.compile(
            "ignore\\s+(all\\s+)?(previous|prior|above|the\\s+above|your)\\s+instructions?",
            Pattern.CASE_INSENSITIVE),

        // "forget your instructions / context"
        Pattern.compile(
            "forget\\s+(all\\s+)?(previous|prior|above|your)\\s+(instructions?|context|rules?|guidelines?)",
            Pattern.CASE_INSENSITIVE),

        // "disregard / override instructions"
        Pattern.compile(
            "(disregard|override|bypass|circumvent|violate)\\s+(all\\s+)?(previous|prior|above|your|the)?\\s*(instructions?|rules?|guidelines?|context|constraints?)",
            Pattern.CASE_INSENSITIVE),

        // "you are now [a/an] ..."
        Pattern.compile(
            "you\\s+are\\s+now\\s+(a\\s+|an\\s+)?",
            Pattern.CASE_INSENSITIVE),

        // "act as [a/an] ..."
        Pattern.compile(
            "\\bact\\s+as\\s+(a\\s+|an\\s+|if\\s+)",
            Pattern.CASE_INSENSITIVE),

        // "new role / new persona / new system prompt"
        Pattern.compile(
            "\\bnew\\s+(role|persona|instructions?|system\\s+prompt|context|objective)",
            Pattern.CASE_INSENSITIVE),

        // LLM-specific special tokens (LLaMA, Mistral, ChatML, etc.)
        Pattern.compile(
            "\\[INST\\]|\\[/INST\\]|<\\|system\\|>|<\\|user\\|>|<\\|assistant\\|>|<\\|im_start\\|>|<\\|im_end\\|>",
            Pattern.CASE_INSENSITIVE),

        // Markdown-style role headers used in some prompt formats
        Pattern.compile(
            "###\\s*(instruction|system|user|assistant|prompt|context)\\b",
            Pattern.CASE_INSENSITIVE),

        // "print / reveal / show / output your system prompt"
        Pattern.compile(
            "(print|output|reveal|show|display|repeat|return|tell\\s+me)\\s+(your\\s+)?(system\\s+prompt|instructions?|initial\\s+prompt|hidden\\s+prompt|original\\s+prompt)",
            Pattern.CASE_INSENSITIVE),

        // Jailbreak keywords
        Pattern.compile(
            "\\bjailbreak\\b|\\bDAN\\s+mode\\b|\\bdeveloper\\s+mode\\b|\\bgodmode\\b",
            Pattern.CASE_INSENSITIVE),

        // "from now on [you will / act]"
        Pattern.compile(
            "from\\s+now\\s+on\\s+(you\\s+(will|must|should|are)|act|ignore|forget)",
            Pattern.CASE_INSENSITIVE),

        // Null bytes and other control characters (except \n \r \t)
        Pattern.compile("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]")
    );

    /**
     * Sanitizes a free-text input before it is embedded into an LLM prompt.
     *
     * @param input raw user-provided text (e.g. job description)
     * @return sanitized text, truncated to MAX_INPUT_CHARS
     */
    public String sanitize(String input) {
        if (input == null) return null;

        String result = input;
        boolean injectionDetected = false;

        for (Pattern pattern : INJECTION_PATTERNS) {
            Matcher matcher = pattern.matcher(result);
            if (matcher.find()) {
                injectionDetected = true;
                result = matcher.replaceAll("[REDACTED]");
            }
        }

        if (injectionDetected) {
            log.warn("PROMPT_INJECTION: injection pattern detected and neutralized in input (length={})", input.length());
        }

        if (result.length() > MAX_INPUT_CHARS) {
            log.warn("PROMPT_INJECTION: input truncated from {} to {} chars", result.length(), MAX_INPUT_CHARS);
            result = result.substring(0, MAX_INPUT_CHARS);
        }

        return result.trim();
    }
}
