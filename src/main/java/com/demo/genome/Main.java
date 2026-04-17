package com.demo.genome; // puts this class inside the root genome package

import com.demo.genome.ai.PythonAiBridge;
import com.demo.genome.model.*;
import com.demo.genome.pipeline.ContextBuilder;
import com.demo.genome.pipeline.GenomeValidator;
import com.demo.genome.pipeline.ToyGenomeRedactor;
import com.demo.genome.scanner.ToyGenomeScanner;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;


public class Main { // declares the main class
    public static void main(String[] args) throws IOException {

        ObjectMapper mapper = new ObjectMapper();

        InputStream inputStream = Main.class.getClassLoader().getResourceAsStream("sample-data/genome-model-examples.json");

        if (inputStream == null) {
            throw new RuntimeException("Could not find sample-data/genome-dataset.json");
        }

        JsonNode root = mapper.readTree(inputStream);
        String referenceSequence = root.get("reference_sequence").asText();
        JsonNode samples = root.get("samples");
/*
        GenomeRecord record = new GenomeRecord("sample-001",//genomic sample ID
                "ACGTACGTACGTGATTACAACCGGTT", //reference sequence
                "ACGTTCGTACGTGATTACATCCGGTT");//given input sequence.//ACGTTCGTACGTGATTACATCCGGTT
*/
        System.out.println("=== TOY GENOMIC PRIVACY PIPELINE ===\\n");// title banner

        for (JsonNode sampleNode : samples) {
            String sampleId = sampleNode.get("sample_id").asText();
            String observedSequence = sampleNode.get("observed_sequence").asText();

            GenomeRecord record = new GenomeRecord(
                    sampleId,
                    referenceSequence,
                    observedSequence
            );

            System.out.println("1) Original record \n"); //prints original genome record as JSON
            System.out.println(record.toJson());//prints out the original genome.

            ToyGenomeScanner scanner = new ToyGenomeScanner(); //creates the scanner object
            List<ScanFinding> findings = scanner.scan(record); //runs the scanner on the genome record and returns a list of findings.

            if (findings.isEmpty()) { //checks the scanner and finds nothing.
                System.out.println("\n2) Scanner finding\n");
                System.out.println("No privacy finding for this sample.");
                System.out.println("\n============================\n");
                continue;
            }

            ScanFinding finding = findings.get(0); //takes the first finding from
            System.out.println("\n2) Scanner finding\n");//printing the second stage label.
            System.out.println(finding.toJson());//prints original genome record as JSON.

            ContextBuilder contextBuilder = new ContextBuilder();//creates the context builder object.
            PrivacyContext privacyContext = contextBuilder.build(record, finding); //builds the privacy context from the record
            System.out.println("\n3) Privacy context\n");// showing the third stage.
            System.out.println(privacyContext.toJson());//printing the privacy context in json form.

            PythonAiBridge ai = new PythonAiBridge("python3", "src/main/python/ai_engine.py");
            TriageResult triageResult = ai.assess(privacyContext);
            System.out.println("\n4) Mini AI triage\n");
            System.out.println(triageResult.toJson());

            ToyGenomeRedactor genomeRedactor = new ToyGenomeRedactor(); //creating the redactor object.
            RedactionPlan redactionPlan = genomeRedactor.buildPlan(privacyContext, triageResult);
            System.out.println("\n5) Redaction plan\n"); // prints the fifth stage label
            System.out.println(redactionPlan.toJson()); // prints the redaction plan as JSON

            GenomeValidator validator = new GenomeValidator(); // creates the validator object
            ValidationResult validationResult = validator.validate(privacyContext, redactionPlan); // validates whether the redaction plan actually worked
            System.out.println("\n6) Validation\n"); // prints the sixth stage label
            System.out.println(validationResult.toJson()); // prints the validation result as JSON

            System.out.println("\\n=== END DEMO ===");


        }
    }
}