package com.demo.genome.model; //package the file belongs to

import com.demo.genome.util.JsonUtil; //imports a utility class


public record GenomeRecord(String sampleId, String referenceSequence,String observedSequence){
    //defines a record in java
    //creates a constructor and getter setter for all the variables given in the parameters
    //fiels:
    //-sampleId: gives a unique id for the genome sequence
    //- referenceSequence → expected DNA sequence
    //-observeredSequence -> Actual DNA Sequences

    public String toJson() {
        return """
                {
                
                    "sample_id": %s,
                    "reference_sequence": %s,
                    "observed_sequence":%s
                
                }
                """.formatted(JsonUtil.str(sampleId), JsonUtil.str(referenceSequence), JsonUtil.str(observedSequence));
    }
   //produces a json file with all these values listed.

}
