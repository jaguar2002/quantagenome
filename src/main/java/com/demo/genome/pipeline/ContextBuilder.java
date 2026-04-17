package com.demo.genome.pipeline;

import com.demo.genome.model.GenomeRecord;
import com.demo.genome.model.PrivacyContext;
import com.demo.genome.model.ScanFinding;

import java.util.List;

public class ContextBuilder {

    public PrivacyContext build(GenomeRecord record, ScanFinding finding) {
        int mutationCount = finding.mutations().size();
        int motifCount = finding.identifyingMotifs().size();

        double gcRatio = gcRatio(record.observedSequence());
        double sensitiveSpanRatio = sensitiveSpanRatio(record.observedSequence(), finding.identifyingMotifs());

        double mutationRate = record.observedSequence().isEmpty()
                ? 0.0
                : (double) mutationCount / record.observedSequence().length();

        double[] features = new double[]{
                mutationRate,
                motifCount,
                gcRatio,
                sensitiveSpanRatio
        };

        return new PrivacyContext(
                finding.findingId(),
                mutationCount,
                motifCount,
                gcRatio,
                sensitiveSpanRatio,
                features,
                record,
                finding
        );
    }

    private double gcRatio(String sequence) {
        if (sequence == null || sequence.isEmpty()) {
            return 0.0;
        }

        int gcCount = 0;

        for (int i = 0; i < sequence.length(); i++) {
            char base = Character.toUpperCase(sequence.charAt(i));
            if (base == 'G' || base == 'C') {
                gcCount++;
            }
        }

        return (double) gcCount / sequence.length();
    }

    private double sensitiveSpanRatio(String sequence, List<String> motifs) {
        if (sequence == null || sequence.isEmpty() || motifs.isEmpty()) {
            return 0.0;
        }

        int covered = 0;
        boolean[] mask = new boolean[sequence.length()];

        for (String motif : motifs) {
            int fromIndex = 0;

            while (true) {
                int index = sequence.indexOf(motif, fromIndex);
                if (index < 0) {
                    break;
                }

                for (int i = index; i < index + motif.length() && i < mask.length; i++) {
                    if (!mask[i]) {
                        mask[i] = true;
                        covered++;
                    }
                }

                fromIndex = index + 1;
            }
        }

        return (double) covered / sequence.length();
    }
}