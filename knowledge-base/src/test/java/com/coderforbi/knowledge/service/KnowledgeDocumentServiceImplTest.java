package com.coderforbi.knowledge.service;

import com.coderforbi.knowledge.checksum.impl.KnowledgeChecksumServiceImpl;
import com.coderforbi.knowledge.domain.*;
import com.coderforbi.knowledge.exception.*;
import com.coderforbi.knowledge.repository.impl.InMemoryKnowledgeDocumentRepositoryImpl;
import com.coderforbi.knowledge.service.impl.KnowledgeDocumentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Tests des règles de gouvernance et de versionnement. */
class KnowledgeDocumentServiceImplTest {
    private static final Instant NOW = Instant.parse("2026-12-04T20:00:00Z");
    private InMemoryKnowledgeDocumentRepositoryImpl repository;
    private KnowledgeDocumentService service;

    @BeforeEach void setUp() {
        repository = new InMemoryKnowledgeDocumentRepositoryImpl();
        service = new KnowledgeDocumentServiceImpl(repository,
                new KnowledgeChecksumServiceImpl(), Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test void shouldCreateDraftDocumentAndFirstVersion() {
        // La création produit une identité stable et une première version DRAFT.
        KnowledgeDocument document = create("KD-1", "BR-1", "contenu v1");
        assertEquals(1, document.versions().size());
        assertEquals(KnowledgeDocumentStatus.DRAFT, document.versions().get(0).status());
        assertFalse(document.versions().get(0).checksumSha256().isBlank());
    }

    @Test void shouldCreateNewVersionAndKeepHistory() {
        // Un contenu différent crée la version suivante sans supprimer l'ancienne.
        create("KD-1", "BR-1", "contenu v1");
        KnowledgeDocument result = service.addVersion("KD-1", "contenu v2", "text/markdown",
                NOW, null, provenance("BR-1"), "aissa");
        assertEquals(2, result.versions().size());
        assertEquals(2, result.versions().get(1).versionId().versionNumber());
    }

    @Test void shouldRejectDuplicateContent() {
        // Le même contenu, y compris avec une fin de ligne différente, ne crée pas de version.
        create("KD-1", "BR-1", "ligne1\r\nligne2");
        assertThrows(DuplicateKnowledgeContentException.class, () ->
                service.addVersion("KD-1", "ligne1\nligne2", "text/markdown",
                        NOW, null, provenance("BR-1"), "aissa"));
    }

    @Test void shouldValidateThenDeprecateVersion() {
        // Le cycle DRAFT vers VALIDATED puis DEPRECATED est autorisé.
        create("KD-1", "BR-1", "contenu");
        service.validateVersion("KD-1", 1);
        KnowledgeDocument result = service.deprecateVersion("KD-1", 1);
        assertEquals(KnowledgeDocumentStatus.DEPRECATED,
                result.versions().get(0).status());
    }

    @Test void shouldRejectDraftDeprecation() {
        // Une version non validée ne peut pas être dépréciée directement.
        create("KD-1", "BR-1", "contenu");
        assertThrows(KnowledgeGovernanceException.class,
                () -> service.deprecateVersion("KD-1", 1));
    }

    @Test void shouldFindApplicableValidatedVersion() {
        // La version validée applicable à la date est choisie en priorité.
        create("KD-1", "BR-1", "contenu");
        service.validateVersion("KD-1", 1);
        KnowledgeDocumentVersion version = service.findApplicableVersion("KD-1", NOW).orElseThrow();
        assertEquals(1, version.versionId().versionNumber());
    }

    @Test void shouldDeclareConflictAndMarkValidatedVersion() {
        // Une contradiction explicite conserve la relation et bloque la version validée.
        create("KD-1", "BR-1", "règle 1");
        create("KD-2", "JIRA-1", "ticket contradictoire");
        service.validateVersion("KD-1", 1);
        KnowledgeDocument result = service.declareConflict("KD-1", "KD-2", "Attendus différents");
        assertEquals(KnowledgeRelationshipType.CONFLICTS_WITH,
                result.relationships().get(0).type());
        assertEquals(KnowledgeDocumentStatus.CONFLICTING,
                result.versions().get(0).status());
    }

    @Test void shouldRejectInvalidValidityPeriod() {
        // Une fin d'applicabilité ne peut pas précéder le début.
        assertThrows(IllegalArgumentException.class, () -> service.createDocument(
                "KD-1", "Titre", KnowledgeSourceType.BUSINESS_RULE, "BR-1",
                "coderforbi", "agent", "owner", Set.of("PROJECT:coderforbi"),
                "contenu", "text/markdown", NOW, NOW.minusSeconds(1),
                provenance("BR-1"), "aissa"));
    }

    private KnowledgeDocument create(String id, String sourceReference, String content) {
        return service.createDocument(id, "Titre " + id, KnowledgeSourceType.BUSINESS_RULE,
                sourceReference, "coderforbi", "agent", "owner",
                Set.of("PROJECT:coderforbi"), content, "text/markdown",
                NOW, null, provenance(sourceReference), "aissa");
    }

    private KnowledgeProvenance provenance(String reference) {
        return new KnowledgeProvenance("TEST", reference, null, NOW, "test-suite");
    }
}
