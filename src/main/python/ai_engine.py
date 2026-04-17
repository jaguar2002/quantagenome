import sys #sys module used so the program can read raw input
import json #imports the json module used to parse the inpput json file.
import math #used for mathematical functions needed for ML

print(sys.executable, file=sys.stderr)
print(sys.version, file=sys.stderr)

def sigmoid(x): #relu function used to keep the values between 0 and 1 for the model
    return 1 / (1 + math.exp(-x))  #sigmoid function larger values towards 1, smaller towards 0

def predict(features): #define a function that takes a list of numeric features and return a probability.

    bias = -1.2 # setting a decent bias value
    weights = [3.5,1.8,0.7,2.1]  #defines the weightage for each given feature of determining mutations mutations motiffs GC and sensitive span

    z = bias #sets the bias value to z
    for w,x in zip(weights,features):
        z += w * x #changing the bias by multiplying weights and features (dot product)

    return sigmoid(z) #converting into a raw final score

def build_explanation(data,probability): #produces human-readable text based on output.

    reasons = [] #creating an empty list that will store explanations of each mutation/motiff
    if data["mutation_count"] >= 3: #check if the input has 3 or more mutations.
        reasons.append("multiple mutations detected")#adds this reason to the list of mutations if there are multiple mutations
    if data["identifying_motif_count"] >= 1:
        reasons.append("identifying motifs present")#adds this reason if motifs are detected
    if data["sensitive_span_ratio"] >= 0.20:
        reasons.append("large sensitive span")#adds this reason if sensitive portion is large.
    if not reasons:
        reasons.append("low-risk genomic pattern")#adds this as the default if no such motiffs and mutations are detected.

    return ( #starts returning a combined explanation string
        "Mini AI predicts this sample is privacy sensitive because "
        + ", ".join(reasons)
        + f". Predicted sensitivity score={probability:.4f}."
    ) #closes the multi line return expression

def main(): #defines main function that runs the script.

    raw = sys.stdin.read() #reads all the incoming text from standard input a single string.
    data = json.loads(raw) #converts the input json file into a python dictionary

    probability = predict(data["features"]) #sends the features list from the input
    sensitive = probability >= 0.5#marks the sample as sensitive if the probability of mutations or motiffs is higher than 50 percent

    result = {
        "sensitive":sensitive,
        "confidence":round(probability,4),
        "explanation":build_explanation(data,probability)
    } #gives full final result

    print(json.dumps(result)) #converts the result text into a json file

if __name__ == "__main__":
    main() #main method


