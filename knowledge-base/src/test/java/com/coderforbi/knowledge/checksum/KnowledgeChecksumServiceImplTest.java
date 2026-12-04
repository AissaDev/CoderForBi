package com.coderforbi.knowledge.checksum;

import com.coderforbi.knowledge.checksum.impl.KnowledgeChecksumServiceImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de l'identité cryptographique des contenus. */
class KnowledgeChecksumServiceImplTest {
    private final KnowledgeChecksumService service = new KnowledgeChecksumServiceImpl();

    @Test void shouldReturnSameChecksumForSameContent() {
        // Un contenu inchangé doit conserver une identité stable.
        assertEquals(service.calculateSha256("règle"), service.calculateSha256("règle"));
    }

    @Test void shouldNormalizeLineEndings() {
        // Une différence Windows/Linux de fin de ligne ne crée pas une nouvelle version.
        assertEquals(service.calculateSha256("ligne1\r\nligne2"),
                service.calculateSha256("ligne1\nligne2"));
    }

    @Test void shouldRejectNullContent() {
        // Un contenu null ne possède pas d'identité documentaire valide.
        assertThrows(IllegalArgumentException.class, () -> service.calculateSha256(null));
    }
}
