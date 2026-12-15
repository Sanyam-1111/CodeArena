package plagiarism.algorithms;

import java.util.List;
import models.Token;
import models.TokenSequence;

public class LevenshteinSimilarityAlgorithm implements SimilarityAlgorithm {

    @Override
    public double computeSimilarity(TokenSequence seqA, TokenSequence seqB) {
        if (seqA == null || seqB == null) {
            throw new IllegalArgumentException("Token sequences cannot be null.");
        }

        List<Token> tokensA = seqA.getTokens();
        List<Token> tokensB = seqB.getTokens();
        int length = Math.max(tokensA.size(), tokensB.size());
        if (length == 0) {
            return 0.0;
        }

        int[] distances = new int[tokensB.size() + 1];
        for (int j = 0; j < distances.length; j++) {
            distances[j] = j;
        }
        for (int i = 1; i <= tokensA.size(); i++) {
            int diagonal = distances[0];
            distances[0] = i;
            for (int j = 1; j < distances.length; j++) {
                int above = distances[j];
                int cost = tokensA.get(i - 1).getValue().equals(tokensB.get(j - 1).getValue()) ? 0 : 1;
                distances[j] = Math.min(diagonal + cost, Math.min(above, distances[j - 1]) + 1);
                diagonal = above;
            }
        }
        return (length - distances[tokensB.size()]) * 100.0 / length;
    }

    @Override
    public String getAlgorithmName() {
        return "Levenshtein";
    }
}
