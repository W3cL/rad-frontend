import pandas as pd
from sklearn.ensemble import RandomForestRegressor
import joblib

# Load dataset
df = pd.read_csv('ct_1000_dataset.csv')

# Prepare inputs and outputs
# Anatomical region encoding
region_map = {'Chest': 0, 'Abdomen': 1, 'Head': 2, 'Spine': 3, 'Pelvis': 1, 'Extremity': 3}
df['region_idx'] = df['region'].map(region_map)

X = df[['kvp', 'mas', 'pitch', 'region_idx']]
y = df['quality_score']

# Train model
model = RandomForestRegressor(n_estimators=100, random_state=42)
model.fit(X, y)

# Save model
joblib.dump(model, 'ct_module/ct_model.pkl')
print("Model trained and saved as ct_module/ct_model.pkl")
