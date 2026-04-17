package com.demo.genome.scanner;

import com.demo.genome.model.GenomeRecord;
import com.demo.genome.model.Mutation;
import com.demo.genome.model.ScanFinding;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ToyGenomeScanner {

    public static final List<String> IDENTIFYING_MOTIFS = List.of("GATTACA", "TTGACA");

    public List<ScanFinding> scan(GenomeRecord record){
     String ref = record.referenceSequence();
     String obs = record.observedSequence();
     List<Mutation> mutations = new ArrayList<>();

     for(int i = 0; i < Math.min(ref.length(),obs.length());i++){

         if(ref.charAt(i) != obs.charAt(i)){
             mutations.add(new Mutation(i + 1, ref.charAt(i), obs.charAt(i)));
         }

     }

     List<String> motifs = new ArrayList<>();

        for(String motif : IDENTIFYING_MOTIFS){
            if(obs.contains(motif)){
                motifs.add(motif);
            }
        }

        if(mutations.isEmpty() && motifs.isEmpty()){
            return List.of();
        }

        return List.of(
                new ScanFinding(
                        "finding-" + Instant.now().toEpochMilli(),
                        "toy/genome/privacy-risk",
                        motifs.isEmpty() ? "MEDIUM" : "HIGH",
                        record.sampleId(),
                        obs.length(),
                        mutations,
                        motifs,
                        obs
                ));

    }



}
