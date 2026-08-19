from flask import Flask, request, jsonify

app = Flask(__name__)

def analyze_transaction(data):
    amount = float(data.get("amount", 0))
    location = str(data.get("location", "")).strip().lower()
    category = str(data.get("category", "")).strip().lower()

    score = 0
    reasons = []

    # Demo rules. Replace these with a trained ML model for production.
    if amount >= 10000:
        score += 40
        reasons.append("High transaction amount")
    elif amount >= 5000:
        score += 20
        reasons.append("Above-normal transaction amount")

    risky_categories = {"electronics", "jewellery", "gaming"}
    if category in risky_categories:
        score += 15
        reasons.append("Higher-risk spending category")

    if location in {"unknown", "unusual", "foreign"}:
        score += 25
        reasons.append("Unusual transaction location")

    suspicious = score >= 50

    return {
        "risk_score": min(score, 100),
        "suspicious": suspicious,
        "reason": ", ".join(reasons) if reasons else "Transaction appears normal"
    }

@app.get("/health")
def health():
    return jsonify({"status": "Fraud service is running"})

@app.post("/analyze")
def analyze():
    return jsonify(analyze_transaction(request.get_json() or {}))

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)
