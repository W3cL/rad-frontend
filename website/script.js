/* RadiSafe Website – Full Frontend & Backend Integration */

const API_BASE = "http://localhost:8000/api";
let authToken = null;
let currentScreen = 1;
const totalScreens = 14;

// Application State
const state = {
    patientId: null,
    patientPk: null,
    modality: "XRAY",          // Changed to X-Ray flow
    bodyRegion: "Chest",
    kvp: 120,
    mAs: 200,
    xrayUnit: {
        manufacturer: "Philips",
        model: "DigitalDiagnost C90",
        tubeType: "Rotating",
        gridAvailable: true,
        qaPassedId: null        // holds saved unit's DB id after confirm
    }
};

window.onload = () => {
    setTimeout(() => { nextScreen(); }, 2000);
};

/* ─────────────── Navigation ─────────────── */

async function nextScreen() {
    if (currentScreen === 5) {
        const success = await handleLogin();
        if (!success) return;
    }
    if (currentScreen === 8) {
        const success = await createPatient();
        if (!success) return;
    }
    if (currentScreen === 9) {
        const success = await saveXrayUnit();
        if (!success) return;
    }
    if (currentScreen === 10) {
        const success = await startOptimization();
        if (!success) return;
    }

    const next = currentScreen + 1;
    if (next <= totalScreens) {
        document.getElementById(`s${currentScreen}`).classList.remove('active');
        document.getElementById(`s${next}`).classList.add('active');
        currentScreen = next;

        if (next === 6) {
            // Entering Dashboard: Load real stats
            fetchDashboardStats();
        }

        if (next === 9) {
            // Entering X-Ray unit screen: load saved units from backend
            loadXrayUnits();
        }

        if (next === 12) {
            setTimeout(() => { nextScreen(); }, 3000);
        }
    }
}

function prevScreen() {
    if (currentScreen > 1) {
        document.getElementById(`s${currentScreen}`).classList.remove('active');
        const prev = currentScreen - 1;
        document.getElementById(`s${prev}`).classList.add('active');
        currentScreen = prev;
    }
}

/* ─────────────── Auth ─────────────── */

async function handleLogin() {
    const email    = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    try {
        const res  = await fetch(`${API_BASE}/accounts/login/`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: email, password })
        });
        const data = await res.json();
        if (data.token) {
            authToken = data.token;
            console.log("✅ Logged in");
            return true;
        }
        alert("Login Failed. Check your credentials.");
        return false;
    } catch (e) {
        console.error("Login Error:", e);
        alert("Backend Offline (127.0.0.1:8000). Ensure Django server is running.");
        return false;
    }
}

/* ─────────────── Patient ─────────────── */

async function createPatient() {
    const name   = document.getElementById('p-name').value;
    const pId    = document.getElementById('p-id').value;
    const age    = document.getElementById('p-age').value;
    const weight = document.getElementById('p-weight').value;
    try {
        const res  = await fetch(`${API_BASE}/patients/setup/`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Token ${authToken}`
            },
            body: JSON.stringify({
                name, patient_id: pId,
                age: parseInt(age), weight: parseFloat(weight),
                gender: "Male", body_region: state.bodyRegion
            })
        });
        const data = await res.json();
        if (data.id) {
            state.patientPk = data.id;
            state.patientId = pId;
            return true;
        }
        return false;
    } catch (e) {
        console.error("Patient Create Error:", e);
        return false;
    }
}

/* ─────────────── X-Ray Unit Screen Logic ─────────────── */

let xrayGridOn = true;
let selectedTube = "Rotating";

function selectTubeType(type) {
    selectedTube = type;
    state.xrayUnit.tubeType = type;

    const rotBtn = document.getElementById('xray-btn-rotating');
    const fixBtn = document.getElementById('xray-btn-fixed');

    if (type === 'Rotating') {
        rotBtn.style.border = '2px solid #1A73E8';
        rotBtn.style.background = '#EFF6FF';
        rotBtn.style.color = '#1A73E8';
        rotBtn.style.fontWeight = '700';
        fixBtn.style.border = '2px solid #E2E8F0';
        fixBtn.style.background = 'white';
        fixBtn.style.color = '#64748B';
        fixBtn.style.fontWeight = '600';
    } else {
        fixBtn.style.border = '2px solid #1A73E8';
        fixBtn.style.background = '#EFF6FF';
        fixBtn.style.color = '#1A73E8';
        fixBtn.style.fontWeight = '700';
        rotBtn.style.border = '2px solid #E2E8F0';
        rotBtn.style.background = 'white';
        rotBtn.style.color = '#64748B';
        rotBtn.style.fontWeight = '600';
    }
}

function toggleGrid() {
    xrayGridOn = !xrayGridOn;
    state.xrayUnit.gridAvailable = xrayGridOn;
    const track = document.getElementById('xray-grid-track');
    const thumb = document.getElementById('xray-grid-thumb');
    if (xrayGridOn) {
        track.style.background = '#1A73E8';
        thumb.style.left = '27px';
    } else {
        track.style.background = '#CBD5E1';
        thumb.style.left = '3px';
    }
}

function onManufacturerChange() {
    const val = document.getElementById('xray-manufacturer').value;
    state.xrayUnit.manufacturer = val;
}

function showXrayMsg(msg, isError = false) {
    const banner = document.getElementById('xray-msg-banner');
    const text   = document.getElementById('xray-msg-text');
    text.textContent = msg;
    banner.style.display = 'flex';
    if (isError) {
        banner.style.background = 'linear-gradient(135deg, #FFF1F2, #FFE4E6)';
        banner.style.borderColor = '#FECDD3';
        text.style.color = '#BE123C';
    } else {
        banner.style.background = 'linear-gradient(135deg, #EFF6FF, #DBEAFE)';
        banner.style.borderColor = '#BFDBFE';
        text.style.color = '#1D4ED8';
    }
}

/* Load saved units from Django backend */
async function loadXrayUnits() {
    const listEl = document.getElementById('xray-units-list');
    if (!authToken) {
        listEl.innerHTML = `<div style="text-align:center;padding:16px;color:#94A3B8;font-size:13px;background:white;border-radius:12px;box-shadow:0 1px 4px rgba(0,0,0,0.06);">Sign in first to view saved units.</div>`;
        return;
    }
    listEl.innerHTML = `<div style="text-align:center;padding:16px;color:#94A3B8;font-size:13px;">Loading…</div>`;
    try {
        const res  = await fetch(`${API_BASE}/patients/xray-units/list/`, {
            headers: { 'Authorization': `Token ${authToken}` }
        });
        const data = await res.json();
        if (data.units && data.units.length > 0) {
            showXrayMsg(`${data.message} — ${data.count} unit(s) found`);
            listEl.innerHTML = data.units.map(u => `
                <div onclick="selectSavedUnit(${u.id}, '${u.manufacturer}', '${u.model}', '${u.tube_type}', ${u.grid_available})"
                     style="background:white;border-radius:12px;padding:14px 16px;box-shadow:0 2px 8px rgba(0,0,0,0.07);cursor:pointer;border:2px solid transparent;transition:all 0.2s;"
                     id="saved-unit-${u.id}"
                     onmouseover="this.style.borderColor='#1A73E8'"
                     onmouseout="this.style.borderColor='transparent'">
                    <div style="display:flex;align-items:center;justify-content:space-between;">
                        <div>
                            <p style="font-size:14px;font-weight:800;color:#0A1629;margin:0;">${u.manufacturer} – ${u.model}</p>
                            <p style="font-size:12px;color:#64748B;margin:4px 0 0;">${u.tube_type} tube | Grid: ${u.grid_available ? '✓ Yes' : '✗ No'}</p>
                        </div>
                        <span style="background:#EFF6FF;color:#1A73E8;font-size:11px;font-weight:700;padding:4px 10px;border-radius:20px;">Saved</span>
                    </div>
                </div>
            `).join('');
        } else {
            listEl.innerHTML = `<div style="text-align:center;padding:20px;color:#94A3B8;font-size:13px;background:white;border-radius:12px;box-shadow:0 1px 4px rgba(0,0,0,0.06);">No saved units yet. Fill the form and click Confirm Unit.</div>`;
        }
    } catch (e) {
        listEl.innerHTML = `<div style="text-align:center;padding:16px;color:#EF4444;font-size:13px;background:white;border-radius:12px;">Could not connect to backend.</div>`;
    }
}

/* Fill form from a tapped saved unit */
function selectSavedUnit(id, manufacturer, model, tubeType, gridAvailable) {
    document.getElementById('xray-manufacturer').value = manufacturer;
    document.getElementById('xray-model').value = model;
    selectTubeType(tubeType);
    if (gridAvailable !== xrayGridOn) toggleGrid();
    state.xrayUnit.qaPassedId = id;

    // Highlight selected card
    document.querySelectorAll('[id^="saved-unit-"]').forEach(el => {
        el.style.borderColor = 'transparent';
        el.style.background = 'white';
    });
    const card = document.getElementById(`saved-unit-${id}`);
    if (card) {
        card.style.borderColor = '#1A73E8';
        card.style.background = '#EFF6FF';
    }
    showXrayMsg(`Unit selected: ${manufacturer} ${model}`);
}

/* Save X-Ray unit to backend – called when clicking Confirm Unit button or advancing from screen 9 */
async function saveXrayUnit() {
    const manufacturer = document.getElementById('xray-manufacturer').value;
    const model        = document.getElementById('xray-model').value;
    if (!manufacturer || !model) {
        showXrayMsg('Please select a manufacturer and enter a model.', true);
        return false;
    }
    state.xrayUnit.manufacturer = manufacturer;
    state.xrayUnit.model        = model;

    if (!authToken) {
        // Offline / demo: proceed anyway
        return true;
    }
    try {
        const res  = await fetch(`${API_BASE}/patients/xray-units/save/`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Token ${authToken}`
            },
            body: JSON.stringify({
                manufacturer,
                model,
                tube_type: state.xrayUnit.tubeType,
                grid_available: state.xrayUnit.gridAvailable,
                qa_passed: true
            })
        });
        const data = await res.json();
        console.log("X-Ray unit save response:", data.message);
        showXrayMsg(data.message || "x-ray unit details saved");
        if (data.unit) state.xrayUnit.qaPassedId = data.unit.id;
        // Reload list to show newly saved unit
        await loadXrayUnits();
        return true;
    } catch (e) {
        console.error("X-Ray Unit Save Error:", e);
        // Still proceed
        return true;
    }
}

/* Confirm Unit button handler – saves + advances to next screen */
async function confirmXrayUnit() {
    const btn = document.getElementById('xray-confirm-btn');
    btn.textContent = 'Saving…';
    btn.disabled = true;
    const ok = await saveXrayUnit();
    btn.textContent = 'Confirm Unit';
    btn.disabled = false;

    if (ok) {
        // If unit already has an id (saved), call confirm endpoint
        if (authToken && state.xrayUnit.qaPassedId) {
            try {
                const res  = await fetch(`${API_BASE}/patients/xray-units/confirm/`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Token ${authToken}`
                    },
                    body: JSON.stringify({ unit_id: state.xrayUnit.qaPassedId })
                });
                const data = await res.json();
                console.log("Confirm response:", data.message);
                showXrayMsg(data.message || "x-ray unit confirmed");
                // Brief pause so user sees the message, then advance
                await new Promise(r => setTimeout(r, 900));
            } catch (e) {
                console.error("Confirm Error:", e);
            }
        }
        // Advance to next screen
        document.getElementById(`s${currentScreen}`).classList.remove('active');
        const next = currentScreen + 1;
        document.getElementById(`s${next}`).classList.add('active');
        currentScreen = next;
        if (next === 12) setTimeout(() => nextScreen(), 3000);
    }
}

/* ─────────────── Optimization ─────────────── */

async function startOptimization() {
    try {
        const res  = await fetch(`${API_BASE}/patients/optimize/`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Token ${authToken}`
            },
            body: JSON.stringify({
                patient_id: state.patientId,
                modality: state.modality,
                kvp: state.kvp,
                mas: state.mAs,
                rotation_time: "0.5s",
                slice_thickness: "2.5mm",
                pitch: "1.0",
                scan_length: "35cm"
            })
        });
        const data = await res.json();
        if (data.optimized_dose) {
            updateComparisonUI(data);
            return true;
        }
        return false;
    } catch (e) {
        console.error("Optimization Error:", e);
        return false;
    }
}

function updateComparisonUI(data) {
    document.getElementById('comp-curr-dose').innerText = "6.2";
    document.getElementById('comp-opt-dose').innerText  = data.optimized_dose;
    document.getElementById('comp-orig-kvp').innerText  = state.kvp;
    document.getElementById('comp-new-kvp').innerText   = "110";
    document.getElementById('comp-orig-mas').innerText  = state.mAs;
    document.getElementById('comp-new-mas').innerText   = "180";
    
    // Save doses to state for finalizing
    state.originalDose = 6.2;
    state.optimizedDose = parseFloat(data.optimized_dose);
}

/* ─────────────── Dashboard Stats & Finalize ─────────────── */

async function fetchDashboardStats() {
    if (!authToken) return;
    try {
        const res = await fetch(`${API_BASE}/patients/dashboard-stats/`, {
            headers: { 'Authorization': `Token ${authToken}` }
        });
        const data = await res.json();
        if (data.total_count !== undefined) {
            document.getElementById('dash-total-studies').innerText = data.total_count;
            document.getElementById('dash-avg-reduction').innerText = Math.round(data.avg_reduction) + "%";
            
            // Build report HTML template
            const buildReportItem = (r) => {
                const date = new Date(r.created_at).toLocaleDateString('en-IN', { day:'2-digit', month:'short' });
                return `
                    <div class="study-item" style="flex-direction: column; gap: 4px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); border: 1px solid #F1F5F9;">
                        <div style="display: flex; justify-content: space-between; align-items: center;">
                            <span style="font-weight: 700; color: #0A1629;">Patient ${r.patient_id || 'N/A'}</span>
                            <span style="color: #10B981; font-weight: 800; font-size: 14px;">-${r.reduction_pct}%</span>
                        </div>
                        <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 4px;">
                            <span style="font-size: 12px; color: #64748B;">${r.modality} · ${r.body_region} · ${date}</span>
                            <span style="font-size: 10px; background: #E6F4EA; color: #10B981; padding: 4px 10px; border-radius: 6px; font-weight: 800; letter-spacing: 0.5px;">FINALIZED</span>
                        </div>
                    </div>
                `;
            };

            // Update Recent Studies list (Dashboard)
            const listEl = document.getElementById('recent-studies-list');
            if (data.recent_records && data.recent_records.length > 0) {
                listEl.innerHTML = data.recent_records.slice(0, 3).map(buildReportItem).join('');
                
                // Also update Full Reports List (Screen 15)
                const fullListEl = document.getElementById('all-reports-list');
                if (fullListEl) {
                    fullListEl.innerHTML = data.recent_records.map(buildReportItem).join('');
                }
            } else {
                listEl.innerHTML = '<div class="study-item"><span>No recent studies</span></div>';
            }
        }
    } catch (e) {
        console.error("Dashboard Stats Error:", e);
    }
}

function goToReports() {
    document.getElementById(`s${currentScreen}`).classList.remove('active');
    document.getElementById('s15').classList.add('active');
    currentScreen = 15;
}

async function finalizeCalibration() {
    if (!authToken) {
        nextScreen();
        return;
    }
    
    // Ensure doses are valid numbers
    const orig = parseFloat(state.originalDose) || 6.2;
    const opt = parseFloat(state.optimizedDose) || 4.2;
    const reduction = Math.round(((orig - opt) / orig) * 100);
    
    // Prepare payload
    const payload = {
        patient_id: state.patientId,
        modality: state.modality,
        region: state.bodyRegion,
        kvp: state.kvp,
        mas: state.mAs,
        original_dose: orig,
        optimized_dose: opt,
        reduction_pct: reduction
    };

    try {
        const res = await fetch(`${API_BASE}/patients/finalize-calibration/`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Token ${authToken}`
            },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        
        // Update Success Screen
        document.getElementById('success-reduction-badge').innerText = `${reduction}% DOSE REDUCED`;
        
        // Refresh dashboard stats for next time
        await fetchDashboardStats();
        
        nextScreen();
    } catch (e) {
        console.error("Finalize Error:", e);
        document.getElementById('success-reduction-badge').innerText = `${reduction}% DOSE REDUCED`;
        nextScreen(); 
    }
}

/* ─────────────── Utility ─────────────── */

function resetApp() {
    // Reset temporary state
    state.patientId = null;
    state.patientPk = null;
    state.originalDose = 0;
    state.optimizedDose = 0;
    
    document.getElementById(`s${currentScreen}`).classList.remove('active');
    document.getElementById('s1').classList.add('active');
    currentScreen = 1;
    
    // Auto-advance after splash
    setTimeout(() => nextScreen(), 2000);
}

function select(el) {
    document.querySelectorAll('.region-card').forEach(c => c.classList.remove('selected'));
    el.classList.add('selected');
    state.bodyRegion = el.innerText.split('\n')[1];
}
