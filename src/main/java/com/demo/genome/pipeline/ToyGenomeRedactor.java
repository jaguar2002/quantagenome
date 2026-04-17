package com.demo.genome.pipeline;

import com.demo.genome.model.PrivacyContext;
import com.demo.genome.model.RedactionPlan;
import com.demo.genome.model.TriageResult;

import java.util.ArrayList;
import java.util.List;



public class ToyGenomeRedactor {

    public RedactionPlan buildPlan(PrivacyContext context, TriageResult triageResult){

        String observed = context.record().observedSequence();
        String redacted = observed;
        List<String> notes = new ArrayList<>();

        if(triageResult.sensitive()){
            for(String motif : context.finding().identifyingMotifs()){
                redacted = redacted.replace(motif, repeat("X", motif.length()));
        }

        notes.add("Masked known identifying motifs");
        notes.add("Did not expose exact mutation coordinates in public output");
        notes.add("Retained coarse biological summary");

            String summary = "Sample contains %d mutations and elevated privacy sensitivity; exact identifying regions have been masked".formatted(context.mutationCount());
            return new RedactionPlan(
                "redaction_proposed",
                "mask_identifying_motifs_and_hid_exact_mutations",
                redacted,
                summary,
                notes
            );

        }

        notes.add("No strong privacy-sensitive pattern detected");
        notes.add("Sequence retained in original form for toy demonstration");

        String summary = "Sample shows low privacy sensitivity in this toy analysis; no identifying motifs required masking.";

        return new RedactionPlan( // returns the final redaction plan for a non-sensitive sample
                "no_redaction_needed", // sets status to show that no masking was needed
                "retain_sequence", // says the strategy was to keep the sequence as-is
                observed, // stores the original observed sequence unchanged
                summary, // stores the public summary
                notes // stores explanatory notes
        );

    }

    private String repeat(String value, int count){
        StringBuilder builder = new StringBuilder();
        for(int i = 0; i < count; i++){
            builder.append(value);
        }
        return builder.toString();
    }

}
