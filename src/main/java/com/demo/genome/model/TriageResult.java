package com.demo.genome.model;

import com.demo.genome.util.JsonUtil;

public record TriageResult(
        boolean sensitive, //if there are enough errors to classify the sequence as sensitive
        double confidence, // probability score of errors from the model above 0.5 indicates insecure data
        String explanation//human-readable explanation from the AI
) {

    public String toJson(){ // converting this object into JSON string
        return """
                
                {
                    "sensitive" : %s, 
                    "confidence" : %.4f,
                    "explanation" : %s
                }             
                """.formatted(sensitive,confidence, JsonUtil.str(explanation));
    }

}
