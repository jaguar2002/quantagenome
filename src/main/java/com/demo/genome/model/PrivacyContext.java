package com.demo.genome.model; //defines the package for this

import com.demo.genome.util.JsonUtil;//

public record PrivacyContext(
        String findingId, //unique id for the gene sequence found from the search result
        int mutationCount, // number of mutations
        int identifyingMotifCount,//number of mutations
        double gcRatio, //ratio of guanine to cytosine (G to C) in the data
        double sensitiveSpanRatio,//portion of sensitive sequences
        double[] features,//numeric feature used by the AI model
        GenomeRecord record, //genome sequences
        ScanFinding finding //another object representing the scan result.
) {

    public String toJson(){
        return """
                {                
                    "finding_id":%s,
                    "mutation_count":%d,
                    "identifying_motif_count":%d,
                    "gc_ratio":%.4f,
                    "sensitive_span_ratio":%.4f,
                    "features":%s            
                }
                """.formatted(
                JsonUtil.str(findingId),
                mutationCount,
                identifyingMotifCount,
                gcRatio,
                sensitiveSpanRatio,
                JsonUtil.doubleArray(features)
        );//converting to JSON string.
    }

}
