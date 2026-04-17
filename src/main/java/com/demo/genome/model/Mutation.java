package com.demo.genome.model;

import com.demo.genome.util.JsonUtil;

public record Mutation(int position, char referenceBase, char observedBase) { //position tells where mutation occured, reference base used as control to see if there is a mutation observed base to see if it matches reference or it's a mutation
    public String toJson(){
        return """
                {
                
                    "position":%d,
                    "reference_base":%s,
                    "observed_base":%s
                
                }
                """.formatted(position, JsonUtil.str(String.valueOf(referenceBase)),JsonUtil.str(String.valueOf(observedBase)));
    } //creates a json file with all relevant data bout the mutation

}
