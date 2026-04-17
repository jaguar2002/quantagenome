package com.demo.genome.model;

public record ValidationResult(
        boolean motifsRemoved,//returns true if motiffs were found
        boolean exactMutationsHidden, //Mutations found
        boolean summaryStillUseful,//gives summary of the find
        boolean valid //if the results are valid or not.
        ) {

        public String toJson(){
            return """
                    
                    "motifs_removed" : %s,
                    "exact_mutations_hidden" : %s,
                    "summary_still_useful" : %s,
                    "valid" : %s
                  
                    """.formatted(
                            motifsRemoved,
                            exactMutationsHidden,
                            summaryStillUseful,
                            valid
            );
        } //json converter

}
