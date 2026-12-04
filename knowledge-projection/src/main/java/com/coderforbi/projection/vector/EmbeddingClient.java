package com.coderforbi.projection.vector;

import java.util.List;

/** Port interchangeable de génération d'embeddings locaux ou externes. */
public interface EmbeddingClient {
    /** Retourne l'identifiant stable du modèle. */
    String modelId();
    /** Retourne la dimension des vecteurs produits. */
    int dimensions();
    /** Génère un vecteur à partir du texte. */
    List<Double> embed(String text);
}
