package com.gusgraujo.atsoptimizer.infrastructure.api;

import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfTextExtractor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

@Component
@RequiredArgsConstructor
public class CandidateInputResolver {

    private final PdfTextExtractor pdfTextExtractor;

    public String resolve(MultipartFile file, String rawJson) {
        if (isValidPdf(file)) {
            return pdfTextExtractor.extract(file);
        }
        if (isValidJson(rawJson)) {
            return rawJson;
        }
        throw new UnsupportedMediaTypeStatusException(
                "Only application/pdf or application/json are supported"
        );
    }

    private boolean isValidPdf(MultipartFile file) {
        return file != null && MediaType.APPLICATION_PDF_VALUE.equals(file.getContentType());
    }

    private boolean isValidJson(String rawJson) {
        return rawJson != null && !rawJson.isBlank();
    }
}