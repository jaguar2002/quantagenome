# QuantaGenome Toy Privacy Pipeline

A toy end-to-end genomic privacy prototype built in **Java + Python**.

This project demonstrates a simplified pipeline for:

- reading genomic sample data from a JSON dataset
- comparing an observed DNA sequence against a reference sequence
- detecting mutations and privacy-sensitive motifs
- building a structured privacy context
- sending that context from Java to a Python AI engine
- predicting whether the sample is privacy-sensitive
- generating a redacted, safer output
- validating that the redaction actually worked

This is **not a real clinical or production genomics system**.  
It is a **toy architecture prototype** designed to model how a larger privacy-aware bioinformatics system could work.

---

## Project goal

The goal of this prototype is to show how genomic data could be processed through a pipeline that:

1. **detects privacy-relevant genomic signals**
2. **uses AI to assess privacy sensitivity**
3. **transforms the result into a safer public version**
4. **validates that risky details were actually hidden**

In simple terms:

**raw genome sample → scan → AI judgment → safe output → validation**

---

## High-level flow

```text
GenomeRecord
→ ToyGenomeScanner
→ ScanFinding
→ ContextBuilder
→ PrivacyContext
→ PythonAiBridge
→ ai_engine.py
→ TriageResult
→ ToyGenomeRedactor
→ RedactionPlan
→ GenomeValidator
→ ValidationResult