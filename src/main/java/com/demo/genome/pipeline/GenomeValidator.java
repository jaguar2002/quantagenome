package com.demo.genome.pipeline;

import com.demo.genome.model.PrivacyContext;
import com.demo.genome.model.RedactionPlan;
import com.demo.genome.model.ValidationResult;

public class GenomeValidator {

    public ValidationResult validate(PrivacyContext context, RedactionPlan plan){

        boolean motifsRemoved = motifsRemoved(context,plan);
        boolean exactMutationsHidden = exactMutationsHidden(context,plan);
        boolean summaryStillUseful = summaryStillUseful(plan);
        boolean valid = motifsRemoved && exactMutationsHidden && summaryStillUseful;

        return new ValidationResult(
                motifsRemoved,
                exactMutationsHidden,
                summaryStillUseful,
                valid
        );

    }

    private boolean motifsRemoved(PrivacyContext privacyContext,RedactionPlan redactionPlan){
        for(String motif : privacyContext.finding().identifyingMotifs()){
            if(redactionPlan.redactedSequence().contains(motif)){
                return false;
            }
        }
        return true;
    }

    private boolean exactMutationsHidden(PrivacyContext context,RedactionPlan plan) {

        String summary = plan.publicSummary();

        for (var mutation : context.finding().mutations()) {

            if (summary.contains((String.valueOf(mutation.position())))) {
                return false;
            }
            if (summary.contains(String.valueOf(mutation.referenceBase()))) {
                return false;
            }
            if (summary.contains(String.valueOf(mutation.observedBase()))) {
                return false;
            }


        }
        return true;
    }

    private boolean summaryStillUseful(RedactionPlan redactionPlan){
        String summary = redactionPlan.publicSummary();
        return summary != null && !summary.isBlank()
                && (summary.contains("mutations") || summary.contains("privacy") || summary.contains("masked"));
    }

}
