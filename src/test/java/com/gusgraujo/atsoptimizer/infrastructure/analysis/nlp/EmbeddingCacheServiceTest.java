package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.EmbeddingPort;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.EmbeddingCacheJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmbeddingCacheServiceTest {

    @Mock private EmbeddingPort embeddingPort;
    @Mock private EmbeddingCacheJpaRepository dbCache;

    private EmbeddingCacheService cacheService;

    @BeforeEach
    void setUp() {
        when(dbCache.findById(anyString())).thenReturn(Optional.empty());
        when(dbCache.save(any())).thenReturn(null);
        when(embeddingPort.modelId()).thenReturn("test-model");
        cacheService = new EmbeddingCacheService(embeddingPort, dbCache, new ObjectMapper());
    }

    @Test
    void primeiro_call_invoca_embed() {
        List<Double> embedding = List.of(0.1, 0.2, 0.3);
        when(embeddingPort.embed("java")).thenReturn(embedding);

        List<Double> result = cacheService.getOrCompute("java");

        assertThat(result).isEqualTo(embedding);
        verify(embeddingPort, times(1)).embed("java");
    }

    @Test
    void segundo_call_mesmo_texto_usa_cache_sem_chamar_embed_novamente() {
        List<Double> embedding = List.of(0.1, 0.2, 0.3);
        when(embeddingPort.embed("java")).thenReturn(embedding);

        cacheService.getOrCompute("java");
        List<Double> secondResult = cacheService.getOrCompute("java");

        assertThat(secondResult).isEqualTo(embedding);
        verify(embeddingPort, times(1)).embed("java");
    }

    @Test
    void textos_diferentes_resultam_em_chamadas_separadas_ao_embed() {
        when(embeddingPort.embed("java")).thenReturn(List.of(1.0, 0.0));
        when(embeddingPort.embed("python")).thenReturn(List.of(0.0, 1.0));

        cacheService.getOrCompute("java");
        cacheService.getOrCompute("python");

        verify(embeddingPort, times(1)).embed("java");
        verify(embeddingPort, times(1)).embed("python");
    }

    @Test
    void mudanca_de_modelo_nao_reutiliza_embedding_antigo() {
        when(embeddingPort.modelId()).thenReturn("model-a", "model-b");
        when(embeddingPort.embed("java")).thenReturn(List.of(1.0), List.of(0.5));

        List<Double> first = cacheService.getOrCompute("java");
        List<Double> second = cacheService.getOrCompute("java");

        assertThat(first).containsExactly(1.0);
        assertThat(second).containsExactly(0.5);
        verify(embeddingPort, times(2)).embed("java");
    }
}
