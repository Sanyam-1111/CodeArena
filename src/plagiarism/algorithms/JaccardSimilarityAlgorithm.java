package plagiarism.algorithms;

import java.util.HashSet;
import java.util.Set;
import models.Token;
import models.TokenSequence;

public class JaccardSimilarityAlgorithm implements SimilarityAlgorithm {

    @Override
    public double computeSimilarity(TokenSequence seqA, TokenSequence seqB) {
        if (seqA == null || seqB == null) {
            throw new IllegalArgumentException("Token sequences cannot be null.");
        }

        Set<String> valuesA = tokenValues(seqA);
        Set<String> valuesB = tokenValues(seqB);
        int sizeA = valuesA.size();
        valuesA.retainAll(valuesB);
        int common = valuesA.size();
        int union = sizeA + valuesB.size() - common;
        return union == 0 ? 0.0 : common * 100.0 / union;
    }

    private Set<String> tokenValues(TokenSequence sequence) {
        Set<String> values = new HashSet<>();
        for (Token token : sequence.getTokens()) {
            values.add(token.getValue());
        }
        return values;
    }

    @Override
    public String getAlgorithmName() {
        return "Jaccard";
    }
}
