let currentUser = JSON.parse(localStorage.getItem('opd_user')) || null;
let allDoctors = [];
let myTokensCache = [];

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('book-date').valueAsDate = new Date();
    if (currentUser) showDashboard();
});

function switchAuthTab(tab) {
    ['login', 'patient-signup', 'hospital-signup'].forEach(t => {
        document.getElementById('form-' + t).classList.add('hidden');
        document.getElementById('tab-' + t).className = 'py-3.5 text-slate-500';
    });
    document.getElementById('form-' + tab).classList.remove('hidden');
    document.getElementById('tab-' + tab).className = 'py-3.5 bg-white text-blue-700 border-b-2 border-blue-700';
    document.getElementById('auth-error').classList.add('hidden');
}

function showAuthError(msg) {
    const el = document.getElementById('auth-error');
    el.textContent = msg;
    el.classList.remove('hidden');
}

document.getElementById('form-login').addEventListener('submit', async (e) => {
    e.preventDefault();
    const res = await fetch('/api/auth/login', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            email: document.getElementById('login-email').value,
            password: document.getElementById('login-password').value
        })
    });
    const data = await res.json();
    if (!res.ok) return showAuthError(data.error || 'Login failed');
    currentUser = data;
    localStorage.setItem('opd_user', JSON.stringify(currentUser));
    showDashboard();
});

document.getElementById('form-patient-signup').addEventListener('submit', async (e) => {
    e.preventDefault();
    const res = await fetch('/api/auth/signup-patient', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: document.getElementById('p-name').value,
            email: document.getElementById('p-email').value,
            phone: document.getElementById('p-phone').value,
            password: document.getElementById('p-pass').value
        })
    });
    const data = await res.json();
    if (!res.ok) return showAuthError(data.error || 'Sign up failed');
    currentUser = data;
    localStorage.setItem('opd_user', JSON.stringify(currentUser));
    showDashboard();
});

document.getElementById('form-hospital-signup').addEventListener('submit', async (e) => {
    e.preventDefault();
    const res = await fetch('/api/auth/signup-hospital', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            hospitalName: document.getElementById('h-name').value,
            address: document.getElementById('h-address').value,
            adminName: document.getElementById('h-admin').value,
            email: document.getElementById('h-email').value,
            phone: document.getElementById('h-phone').value,
            password: document.getElementById('h-pass').value
        })
    });
    const data = await res.json();
    if (!res.ok) return showAuthError(data.error || 'Registration failed');
    currentUser = data;
    localStorage.setItem('opd_user', JSON.stringify(currentUser));
    showDashboard();
});

function logout() {
    localStorage.removeItem('opd_user');
    currentUser = null;
    location.reload();
}

function showDashboard() {
    document.getElementById('auth-view').classList.add('hidden');
    document.getElementById('nav-user-area').classList.remove('hidden');
    document.getElementById('nav-user-badge').textContent = currentUser.name + (currentUser.role === 'HOSPITAL_ADMIN' ? ' (Admin)' : ' (Patient)');
    if (currentUser.role === 'PATIENT') {
        document.getElementById('patient-view').classList.remove('hidden');
        loadPatientDashboard();
    } else {
        document.getElementById('hospital-view').classList.remove('hidden');
        loadHospitalDashboard();
    }
}

function switchPatientTab(tab) {
    ['book', 'doctors', 'settings'].forEach(t => {
        document.getElementById('psec-' + t).classList.add('hidden');
        document.getElementById('ptab-' + t).className = 'px-4 py-2 rounded-lg text-sm font-semibold text-slate-600';
    });
    document.getElementById('psec-' + tab).classList.remove('hidden');
    document.getElementById('ptab-' + tab).className = 'px-4 py-2 rounded-lg text-sm font-bold bg-blue-600 text-white';
}

async function loadPatientDashboard() {
    document.getElementById('set-p-name').value = currentUser.name;
    document.getElementById('set-p-email').value = currentUser.email;
    document.getElementById('set-p-phone').value = currentUser.phone;

    const [hRes, dRes] = await Promise.all([fetch('/api/hospitals'), fetch('/api/doctors')]);
    const hospitals = await hRes.json();
    allDoctors = await dRes.json();

    const hSelect = document.getElementById('book-hospital');
    hSelect.replaceChildren();
    hospitals.forEach(h => {
        const opt = document.createElement('option');
        opt.value = h.id;
        opt.textContent = h.name + ' (' + h.address + ')';
        hSelect.appendChild(opt);
    });
    filterDoctorsForBooking();

    const docGrid = document.getElementById('public-doctors-grid');
    docGrid.replaceChildren();
    allDoctors.forEach(d => {
        const card = document.createElement('div');
        card.className = 'border rounded-xl p-4 bg-slate-50 space-y-1';
        const top = document.createElement('div');
        top.className = 'flex justify-between items-start';
        const title = document.createElement('h4');
        title.className = 'font-bold text-slate-800';
        title.textContent = d.name;
        const badge = document.createElement('span');
        badge.className = 'text-xs px-2 py-0.5 rounded-full font-semibold ' + (d.available ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700');
        badge.textContent = d.available ? 'Available' : 'Unavailable';
        top.append(title, badge);
        const spec = document.createElement('p');
        spec.className = 'text-xs text-blue-700 font-semibold';
        spec.textContent = d.specialization;
        const hosp = document.createElement('p');
        hosp.className = 'text-xs text-slate-600 pt-1';
        hosp.textContent = 'Hospital: ' + d.hospitalName;
        const meta = document.createElement('p');
        meta.className = 'text-xs text-slate-500';
        meta.textContent = 'Timings: ' + d.timings + ' | Fee: ' + d.fee;
        card.append(top, spec, hosp, meta);
        docGrid.appendChild(card);
    });
    loadMyTokens();
}

function filterDoctorsForBooking() {
    const hId = Number(document.getElementById('book-hospital').value);
    const docs = allDoctors.filter(d => d.hospitalId === hId && d.available);
    const dSelect = document.getElementById('book-doctor');
    dSelect.replaceChildren();
    if (docs.length === 0) {
        const opt = document.createElement('option');
        opt.value = '';
        opt.textContent = 'No available doctors at this hospital';
        dSelect.appendChild(opt);
        return;
    }
    docs.forEach(d => {
        const opt = document.createElement('option');
        opt.value = d.id;
        opt.textContent = d.name + ' - ' + d.specialization + ' (' + d.timings + ')';
        dSelect.appendChild(opt);
    });
}

document.getElementById('book-token-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const docId = document.getElementById('book-doctor').value;
    if (!docId) return alert('Please select an available doctor.');
    const res = await fetch('/api/tokens/book', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            patientId: currentUser.id,
            doctorId: docId,
            appointmentDate: document.getElementById('book-date').value,
            appointmentTime: document.getElementById('book-time').value
        })
    });
    const data = await res.json();
    if (!res.ok) return alert(data.error || 'Booking failed');
    loadMyTokens();
    openPrintModal(data);
});

async function loadMyTokens() {
    const res = await fetch('/api/tokens/patient/' + currentUser.id);
    myTokensCache = await res.json();
    const container = document.getElementById('my-tokens-list');
    container.replaceChildren();
    if (myTokensCache.length === 0) {
        const empty = document.createElement('p');
        empty.className = 'text-sm text-slate-400';
        empty.textContent = 'You have not booked any OPD tokens yet.';
        container.appendChild(empty);
        return;
    }
    myTokensCache.forEach((t, idx) => {
        const box = document.createElement('div');
        box.className = 'border rounded-xl p-4 flex flex-wrap justify-between items-center gap-3 bg-slate-50';
        const info = document.createElement('div');
        const row1 = document.createElement('div');
        row1.className = 'flex items-center gap-2';
        const code = document.createElement('span');
        code.className = 'font-extrabold text-blue-700 text-lg';
        code.textContent = t.tokenCode;
        const status = document.createElement('span');
        status.className = 'text-xs px-2 py-0.5 rounded-full bg-amber-100 text-amber-800 font-semibold';
        status.textContent = t.status;
        row1.append(code, status);
        const docLine = document.createElement('p');
        docLine.className = 'text-sm font-bold text-slate-800';
        docLine.textContent = t.doctorName + ' (' + t.specialization + ')';
        const hospLine = document.createElement('p');
        hospLine.className = 'text-xs text-slate-600';
        hospLine.textContent = t.hospitalName;
        const timeLine = document.createElement('p');
        timeLine.className = 'text-xs text-slate-500 mt-0.5';
        timeLine.textContent = t.appointmentDate + ' at ' + t.appointmentTime;
        info.append(row1, docLine, hospLine, timeLine);
        const actions = document.createElement('div');
        actions.className = 'flex gap-2';
        const printBtn = document.createElement('button');
        printBtn.className = 'px-3 py-1.5 bg-blue-600 text-white text-xs font-bold rounded-lg';
        printBtn.textContent = 'Print';
        printBtn.onclick = () => openPrintModal(myTokensCache[idx]);
        const delBtn = document.createElement('button');
        delBtn.className = 'px-3 py-1.5 bg-red-100 hover:bg-red-200 text-red-700 text-xs font-bold rounded-lg';
        delBtn.textContent = 'Delete';
        delBtn.onclick = () => deleteMyToken(t.id);
        actions.append(printBtn, delBtn);
        box.append(info, actions);
        container.appendChild(box);
    });
}

async function deleteMyToken(tokenId) {
    if (!confirm('Cancel and delete your token?')) return;
    const res = await fetch('/api/tokens/' + tokenId + '/patient/' + currentUser.id, { method: 'DELETE' });
    if (res.ok) loadMyTokens();
    else alert('Could not delete token.');
}

document.getElementById('patient-settings-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const res = await fetch('/api/patient/' + currentUser.id + '/settings', {
        method: 'PUT', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: document.getElementById('set-p-name').value,
            phone: document.getElementById('set-p-phone').value,
            password: document.getElementById('set-p-pass').value
        })
    });
    if (res.ok) {
        currentUser = await res.json();
        localStorage.setItem('opd_user', JSON.stringify(currentUser));
        document.getElementById('nav-user-badge').textContent = currentUser.name + ' (Patient)';
        alert('Settings updated!');
    }
});

function openPrintModal(token) {
    document.getElementById('slip-hospital').textContent = token.hospitalName;
    document.getElementById('slip-code').textContent = token.tokenCode;
    document.getElementById('slip-doctor').textContent = token.doctorName + ' (' + token.specialization + ')';
    document.getElementById('slip-patient').textContent = token.patientName + ' (' + token.patientPhone + ')';
    document.getElementById('slip-date').textContent = token.appointmentDate;
    document.getElementById('slip-time').textContent = token.appointmentTime;
    document.getElementById('print-modal').classList.remove('hidden');
}

function closePrintModal() {
    document.getElementById('print-modal').classList.add('hidden');
}

function switchHospitalTab(tab) {
    ['queue', 'settings'].forEach(t => {
        document.getElementById('hsec-' + t).classList.add('hidden');
        document.getElementById('htab-' + t).className = 'px-4 py-2 rounded-lg text-sm font-semibold text-slate-600';
    });
    document.getElementById('hsec-' + tab).classList.remove('hidden');
    document.getElementById('htab-' + tab).className = 'px-4 py-2 rounded-lg text-sm font-bold bg-indigo-600 text-white';
}

async function loadHospitalDashboard() {
    const hId = currentUser.hospitalId;
    const [hRes, dRes, tRes] = await Promise.all([
        fetch('/api/hospital/' + hId),
        fetch('/api/doctors'),
        fetch('/api/tokens/hospital/' + hId)
    ]);
    const hospital = await hRes.json();
    const doctors = (await dRes.json()).filter(d => d.hospitalId === hId);
    const tokens = await tRes.json();

    document.getElementById('admin-hospital-title').textContent = hospital.name + ' - OPD Queue';
    document.getElementById('set-h-name').value = hospital.name;
    document.getElementById('set-h-address').value = hospital.address;
    document.getElementById('set-h-phone').value = hospital.contactPhone;

    const docList = document.getElementById('admin-doctors-list');
    docList.replaceChildren();
    doctors.forEach(d => {
        const item = document.createElement('div');
        item.className = 'border rounded-lg p-3 flex justify-between items-center text-sm bg-slate-50';
        const left = document.createElement('div');
        const dTitle = document.createElement('p');
        dTitle.className = 'font-bold';
        dTitle.textContent = d.name + ' (' + d.specialization + ')';
        const dSub = document.createElement('p');
        dSub.className = 'text-xs text-slate-500';
        dSub.textContent = d.timings + ' | ' + d.fee;
        left.append(dTitle, dSub);
        const right = document.createElement('div');
        right.className = 'flex gap-2';
        const togBtn = document.createElement('button');
        togBtn.className = 'px-2.5 py-1 rounded text-xs font-bold ' + (d.available ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700');
        togBtn.textContent = d.available ? 'Active' : 'Off Duty';
        togBtn.onclick = () => toggleDoctor(d.id);
        const remBtn = document.createElement('button');
        remBtn.className = 'px-2.5 py-1 rounded text-xs font-bold bg-red-100 text-red-700';
        remBtn.textContent = 'Remove';
        remBtn.onclick = () => deleteDoctor(d.id);
        right.append(togBtn, remBtn);
        item.append(left, right);
        docList.appendChild(item);
    });

    const tbody = document.getElementById('hospital-tokens-body');
    tbody.replaceChildren();
    if (tokens.length === 0) {
        const tr = document.createElement('tr');
        const td = document.createElement('td');
        td.colSpan = 6;
        td.className = 'py-6 text-center text-slate-400';
        td.textContent = 'No appointments booked yet.';
        tr.appendChild(td);
        tbody.appendChild(tr);
        return;
    }
    tokens.forEach(t => {
        const tr = document.createElement('tr');
        const tdCode = document.createElement('td');
        tdCode.className = 'py-3 px-3 font-extrabold text-indigo-700';
        tdCode.textContent = t.tokenCode;
        const tdPat = document.createElement('td');
        tdPat.className = 'py-3 px-3';
        const pName = document.createElement('div');
        pName.className = 'font-semibold';
        pName.textContent = t.patientName;
        const pPhone = document.createElement('div');
        pPhone.className = 'text-xs text-slate-500';
        pPhone.textContent = t.patientPhone;
        tdPat.append(pName, pPhone);
        const tdDoc = document.createElement('td');
        tdDoc.className = 'py-3 px-3';
        tdDoc.textContent = t.doctorName;
        const tdDt = document.createElement('td');
        tdDt.className = 'py-3 px-3 text-xs';
        tdDt.textContent = t.appointmentDate + ' | ' + t.appointmentTime;
        const tdSt = document.createElement('td');
        tdSt.className = 'py-3 px-3';
        const stBadge = document.createElement('span');
        stBadge.className = 'px-2 py-0.5 rounded-full text-xs font-semibold bg-blue-100 text-blue-800';
        stBadge.textContent = t.status;
        tdSt.appendChild(stBadge);
        const tdAct = document.createElement('td');
        tdAct.className = 'py-3 px-3 space-x-1';
        const callBtn = document.createElement('button');
        callBtn.className = 'px-2 py-1 bg-amber-500 text-white rounded text-xs font-bold';
        callBtn.textContent = 'Call';
        callBtn.onclick = () => setTokenStatus(t.id, 'IN_CONSULTATION');
        const doneBtn = document.createElement('button');
        doneBtn.className = 'px-2 py-1 bg-emerald-600 text-white rounded text-xs font-bold';
        doneBtn.textContent = 'Done';
        doneBtn.onclick = () => setTokenStatus(t.id, 'COMPLETED');
        tdAct.append(callBtn, doneBtn);
        tr.append(tdCode, tdPat, tdDoc, tdDt, tdSt, tdAct);
        tbody.appendChild(tr);
    });
}

document.getElementById('hospital-settings-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    await fetch('/api/hospital/' + currentUser.hospitalId, {
        method: 'PUT', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: document.getElementById('set-h-name').value,
            address: document.getElementById('set-h-address').value,
            contactPhone: document.getElementById('set-h-phone').value
        })
    });
    alert('Hospital details updated!');
    loadHospitalDashboard();
});

document.getElementById('add-doctor-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    await fetch('/api/hospital/' + currentUser.hospitalId + '/doctors', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: document.getElementById('doc-name').value,
            specialization: document.getElementById('doc-spec').value,
            timings: document.getElementById('doc-time').value,
            fee: document.getElementById('doc-fee').value
        })
    });
    e.target.reset();
    loadHospitalDashboard();
});

async function toggleDoctor(docId) {
    await fetch('/api/hospital/' + currentUser.hospitalId + '/doctors/' + docId + '/toggle', { method: 'PUT' });
    loadHospitalDashboard();
}

async function deleteDoctor(docId) {
    if (!confirm('Remove this doctor?')) return;
    await fetch('/api/hospital/' + currentUser.hospitalId + '/doctors/' + docId, { method: 'DELETE' });
    loadHospitalDashboard();
}

async function setTokenStatus(tokenId, status) {
    await fetch('/api/tokens/' + tokenId + '/hospital/' + currentUser.hospitalId + '/status', {
        method: 'PUT', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status })
    });
    loadHospitalDashboard();
}

