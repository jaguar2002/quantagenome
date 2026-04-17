package com.demo.genome.model; //package that contains all important information

import com.demo.genome.util.JsonUtil; //for json formatting

import java.util.List;//a list for footnotes later added in.

public record RedactionPlan(String status, String strategy, String redactedSequence, String publicSummary, List<String> notes) { //an immutable class (record)

    // Status of file as either safe if it makes the cut or redacted if it isn't.
    // what strategy was used (masking, truncation, etc.)
    // modified sequence after redaction.
    // human-readable explanation
    // additional notes/reasons listed


    public String toJson(){
        return """
                {
                "status": %s, 
                "strategy:": %s,
                "redacted_sequence": %s,
                "public_summary": %s,
                "notes": %s
                }
                """.formatted(
                JsonUtil.str(status),
                JsonUtil.str(strategy),
                JsonUtil.str(redactedSequence),
                JsonUtil.str(publicSummary),
                JsonUtil.stringArray(notes)
        );//creates JSON file of all relevant data.
    }
}
