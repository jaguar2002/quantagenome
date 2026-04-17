package com.demo.genome.model; //package location

import com.demo.genome.util.JsonUtil; //utility for safe JSON formatting

import java.util.List; //List interface
import java.util.stream.Collectors;//Used to create stream to string conversions.

public record ScanFinding(String findingId, //Finding the unique ID of the finding.
                          String ruleId, //Which rule is used to trigger this finding.
                          String severity, //Severity level (HIGH,MEDIUM)
                          String sampleId, //sample identifier
                          int sequenceLength, // length of given DNA sequences
                          List<Mutation> mutations, // count of mutations
                          List<String> identifyingMotifs,//count of motifs
                          String observedSequence//given sequence
                          ) {



    public String toJson(){
        String mutationJson = mutations.stream().map(Mutation::toJson).collect(Collectors.joining(",\n"
                ));
        return """
                {
                "finding_id":%s,
                "rule_id": %s, 
                "severity " : %s,
                "sample_id":%s,
                "sequence_length":%d,
                "mutation_count":%d,
                "mutations":[%s],
                "identifying_motifs":%s,
                "observed_sequence" : %s
                }
                """.formatted(
                        JsonUtil.str(findingId),
                        JsonUtil.str(ruleId),
                        JsonUtil.str(severity),
                        JsonUtil.str(sampleId),
                        sequenceLength,
                        mutations.size(),
                        mutationJson,
                        JsonUtil.stringArray(identifyingMotifs),
                        JsonUtil.str(observedSequence)
        );
    }//producing a json file


}
