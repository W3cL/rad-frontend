import os
import pandas as pd
import joblib
from sklearn.ensemble import RandomForestRegressor
from django.conf import settings

MODEL_FILE = os.path.join(settings.BASE_DIR, 'xray_model.pkl')
DATASET_FILE = os.path.join(settings.BASE_DIR, 'xray_1000_dataset.csv')

def train_and_save_model():
    if not os.path.exists(DATASET_FILE):
        return None

    # Load dataset
    df = pd.read_csv(DATASET_FILE)
    
    # Needs columns: kvp, mas, quality_score
    if 'kvp' not in df.columns or 'mas' not in df.columns or 'quality_score' not in df.columns:
        return None

    X = df[['kvp', 'mas']]
    y = df['quality_score']

    model = RandomForestRegressor(n_estimators=100, random_state=42)
    model.fit(X, y)

    joblib.dump(model, MODEL_FILE)
    return model

def load_or_train_model():
    if os.path.exists(MODEL_FILE):
        return joblib.load(MODEL_FILE)
    else:
        return train_and_save_model()

def get_label_and_feedback(score):
    if score < 60:
        return "Poor", "Poor quality. Increase mAs and kVp"
    elif score <= 85:
        return "Moderate", "Moderate quality. Slight improvement needed"
    else:
        return "Good", "Good quality. Reduce dose if possible"

def predict_xray_quality(kvp, mas):
    model = load_or_train_model()
    if not model:
        # Fallback if no dataset available
        predicted_score = min(max(100 - abs(120 - kvp) * 0.5 - abs(200 - mas) * 0.1, 0), 100)
    else:
        predicted_score = model.predict([[kvp, mas]])[0]
        
    predicted_score = round(float(predicted_score), 1)
    label, feedback = get_label_and_feedback(predicted_score)
    
    return predicted_score, label, feedback
