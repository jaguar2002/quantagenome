package com.demo.genome.ai; // puts this class inside the ai package

import com.demo.genome.model.PrivacyContext; // imports the Java object that will be sent to Python
import com.demo.genome.model.TriageResult; // imports the Java object that will be built from Python's response

import java.io.IOException; // imports IOException for process and stream handling problems
import java.nio.charset.StandardCharsets; // imports UTF-8 support so text encoding stays clean
import java.util.regex.Matcher; // imports Matcher so we can extract values from returned JSON
import java.util.regex.Pattern; // imports Pattern so we can define simple regex parsers

public class PythonAiBridge { // declares the bridge class

    private final String pythonCommand; // stores the Python executable to run, like python3 or .venv/bin/python
    private final String scriptPath; // stores the path to the Python AI script

    public PythonAiBridge(String pythonCommand, String scriptPath) { // constructor that receives the Python executable and script path
        this.pythonCommand = pythonCommand; // saves the Python executable path/command
        this.scriptPath = scriptPath; // saves the Python script path
    } // ends the constructor

    public TriageResult assess(PrivacyContext context) { // main method: sends PrivacyContext to Python and gets back TriageResult
        String requestJson = context.toJson(); // converts the PrivacyContext Java object into JSON text
        System.out.println("DEBUG requestJson:");
        System.out.println(requestJson);
        String responseJson = callPython(requestJson); // sends that JSON to Python and captures the JSON response
        return parseTriageResult(responseJson); // converts the response JSON into a Java TriageResult object
    } // ends the assess method

    private String callPython(String requestJson) { // helper method that actually launches the Python process
        ProcessBuilder processBuilder = new ProcessBuilder(pythonCommand, scriptPath); // builds the command to run the Python script
        processBuilder.redirectErrorStream(false); // keeps stderr separate from stdout so JSON output stays clean

        try { // starts the try block for process execution
            Process process = processBuilder.start(); // launches the Python script as a child process

            process.getOutputStream().write(requestJson.getBytes(StandardCharsets.UTF_8)); //putStream().write(requestJson.getBytes(StandardCharsets.UTF_8)); // writes the request JSON into Python's stdin
            process.getOutputStream().flush(); // flushes the stream so all bytes are actually sent
            process.getOutputStream().close(); // closes stdin so Python knows input is finished

            int exitCode = process.waitFor(); // waits for the Python process to finish and captures its exit code

            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8); // reads Python's stdout as a UTF-8 string
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8); // reads Python's stderr as a UTF-8 string

            if (exitCode != 0) { // checks whether the Python script failed
                throw new RuntimeException("Python AI engine failed. Exit code=" + exitCode + ". stderr=" + stderr); // throws an error with useful debugging info
            } // ends the non-zero-exit-code check

            if (stdout == null || stdout.isBlank()) { // checks whether Python returned no JSON at all
                throw new RuntimeException("Python AI engine returned empty output."); // throws an error if nothing came back
            } // ends the empty-stdout check

            return stdout.trim(); // returns the cleaned Python response JSON
        } catch (IOException e) { // catches low-level process/stream problems
            throw new RuntimeException("Failed to start or communicate with Python AI engine.", e); // wraps and rethrows the error
        } catch (InterruptedException e) { // catches thread interruption while waiting for Python
            Thread.currentThread().interrupt(); // restores the interrupted status on the current thread
            throw new RuntimeException("Interrupted while waiting for Python AI engine.", e); // wraps and rethrows the interruption
        } // ends the catch blocks
    } // ends the callPython helper

    private TriageResult parseTriageResult(String json) { // helper method that converts Python's JSON response into a Java TriageResult
        boolean sensitive = Boolean.parseBoolean(extract(json, "\"sensitive\"\\s*:\\s*(true|false)")); // extracts the sensitive boolean from JSON
        double confidence = Double.parseDouble(extract(json, "\"confidence\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)")); // extracts the confidence number from JSON
        String explanation = unescapeJson(extract(json, "\"explanation\"\\s*:\\s*\"(.*?)\""));

        return new TriageResult( // creates the final Java TriageResult object
                sensitive, // stores whether Python marked the sample as sensitive
                confidence, // stores the returned confidence score
                explanation // stores the returned explanation text
        ); // ends TriageResult creation
    } // ends the parseTriageResult helper

    private String extract(String text, String regex) { // helper method that extracts the first regex match group from a string
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL); // compiles the regex with DOTALL so explanation text can span escaped content safely
        Matcher matcher = pattern.matcher(text); // applies the pattern to the input text

        if (!matcher.find()) { // checks whether the requested field could not be found
            throw new IllegalArgumentException("Could not parse field from JSON: " + regex + " in payload: " + text); // throws a useful parsing error
        } // ends the no-match check

        return matcher.group(1); // returns the first captured match group
    } // ends the extract helper

    private String unescapeJson(String value) { // helper method that converts escaped JSON characters back into normal Java string characters
        return value // starts returning the cleaned string
                .replace("\\n", "\n") // converts escaped newline sequences back into real newlines
                .replace("\\\"", "\"") // converts escaped quotes back into normal quotes
                .replace("\\\\", "\\"); // converts escaped backslashes back into normal backslashes
    } // ends the unescapeJson helper
} // ends the PythonAiBridge class