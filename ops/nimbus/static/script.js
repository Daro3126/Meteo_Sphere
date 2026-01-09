// ----------------- Config -----------------
const WS_BASE = 'ws://localhost:9812';
const API_BASE = 'http://localhost:9812';
let sockets = {};
let charts = {};

// ----------------- Onglets -----------------
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        const tabName = btn.dataset.tab;
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
        btn.classList.add('active');
        document.getElementById(tabName).classList.add('active');
        if (tabName === 'metrics' && !sockets.metrics) initMetricsWS();
        else if (tabName === 'database' && !sockets.db) initDatabaseWS();
        else if (tabName === 'containers' && !sockets.docker) initDockerWS();
    });
});

// ----------------- Charts -----------------
function initCharts() {
    const chartConfig = {
        type: 'line',
        options: {
            responsive: true,
            maintainAspectRatio: true,
            plugins: {legend: {display: false}},
            scales: {y: {beginAtZero: true, max: 100}},
            animation: {duration: 300}
        }
    };

    charts.cpu = new Chart(document.getElementById('cpuChart'), {
        ...chartConfig,
        data: {
            labels: [],
            datasets: [{
                label: 'CPU (%)',
                data: [],
                borderColor: '#667eea',
                backgroundColor: 'rgba(102,126,234,0.1)',
                fill: true,
                tension: 0.4
            }]
        }
    });

    charts.memory = new Chart(document.getElementById('memoryChart'), {
        ...chartConfig,
        data: {
            labels: [],
            datasets: [{
                label: 'Mémoire (%)',
                data: [],
                borderColor: '#10b981',
                backgroundColor: 'rgba(16,185,129,0.1)',
                fill: true,
                tension: 0.4
            }]
        }
    });

    charts.disk = new Chart(document.getElementById('diskChart'), {
        ...chartConfig,
        data: {
            labels: [],
            datasets: [{
                label: 'Disque (%)',
                data: [],
                borderColor: '#f59e0b',
                backgroundColor: 'rgba(245,158,11,0.1)',
                fill: true,
                tension: 0.4
            }]
        }
    });
}

function updateMetricsCharts(data) {
    const now = new Date().toLocaleTimeString();
    const maxPoints = 20;

    if (data.cpu_usage !== undefined) {
        charts.cpu.data.labels.push(now);
        charts.cpu.data.datasets[0].data.push(data.cpu_usage);
        if (charts.cpu.data.labels.length > maxPoints) {
            charts.cpu.data.labels.shift();
            charts.cpu.data.datasets[0].data.shift();
        }
        charts.cpu.update('none');
    }

    if (data.memory_usage !== undefined) {
        charts.memory.data.labels.push(now);
        charts.memory.data.datasets[0].data.push(data.memory_usage);
        if (charts.memory.data.labels.length > maxPoints) {
            charts.memory.data.labels.shift();
            charts.memory.data.datasets[0].data.shift();
        }
        charts.memory.update('none');
    }

    if (data.disk_usage !== undefined) {
        charts.disk.data.labels.push(now);
        charts.disk.data.datasets[0].data.push(data.disk_usage);
        if (charts.disk.data.labels.length > maxPoints) {
            charts.disk.data.labels.shift();
            charts.disk.data.datasets[0].data.shift();
        }
        charts.disk.update('none');
    }
}

// ----------------- WebSockets -----------------
function initMetricsWS() {
    const ws = new WebSocket(`${WS_BASE}/metrics`);
    sockets.metrics = ws;
    ws.onmessage = event => updateMetricsCharts(JSON.parse(event.data));
    ws.onclose = () => {
        delete sockets.metrics;
        setTimeout(initMetricsWS, 3000);
    };
}

function initDatabaseWS() {
    const endpoints = ['active-connection', 'blocking-locks', 'database-transactions', 'table-activity', 'index-activity'];
    endpoints.forEach(ep => {
        const ws = new WebSocket(`${WS_BASE}/ws/db/${ep}`);
        sockets[ep] = ws;
        ws.onmessage = e => updateDBTable(ep, JSON.parse(e.data));
        ws.onclose = () => {
            delete sockets[ep];
            setTimeout(initDatabaseWS, 3000);
        };
    });
}

function initDockerWS() {
    const ws = new WebSocket(`${WS_BASE}/ws/docker/status`);
    sockets.docker = ws;
    ws.onmessage = e => {
        const data = JSON.parse(e.data);
        if (data.erreur) return showNotification(data.erreur, 'error');
        updateContainersGrid(data.containers);
    };
    ws.onclose = () => {
        delete sockets.docker;
        setTimeout(initDockerWS, 5000);
    };
}

// ----------------- PostgreSQL tables -----------------
function updateDBTable(endpoint, data) {
    if (endpoint === 'active-connection') updateConnectionsTable(data);
    else if (endpoint === 'blocking-locks') updateLocksTable(data);
    else if (endpoint === 'database-transactions') updateTransactionsTable(data);
    else if (endpoint === 'table-activity') updateTablesTable(data);
    else if (endpoint === 'index-activity') updateIndexesTable(data);
}

function updateConnectionsTable(data) {
    const tbody = document.querySelector('#connectionsTable tbody');
    if (!data || data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="empty-state">Aucune connexion active</td></tr>';
        return;
    }
    tbody.innerHTML = data.map(c => `
        <tr>
            <td>${c.pid}</td>
            <td>${escapeHtml(c.utilisateur)}</td>
            <td>${escapeHtml(c.application)}</td>
            <td><span class="status-badge status-${c.etat === 'active' ? 'active' : 'idle'}">${c.etat}</span></td>
            <td><div class="query-text" title="${escapeHtml(c.requete)}">${escapeHtml(c.requete)}</div></td>
            <td>${formatDate(c.debut_requete)}</td>
        </tr>
    `).join('');
}

function updateLocksTable(data) {
    const tbody = document.querySelector('#locksTable tbody');
    if (!data || data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3" class="empty-state">Aucun verrou bloquant</td></tr>';
        return;
    }
    tbody.innerHTML = data.map(l => `<tr><td>${l.type_verrou}</td><td>${l.base_de_donnees}</td><td>${l.table_verrou}</td></tr>`).join('');
}

function updateTransactionsTable(data) {
    const tbody = document.querySelector('#transactionsTable tbody');
    if (!data || data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="empty-state">Aucune donnée</td></tr>';
        return;
    }
    tbody.innerHTML = data.map(t => {
        const total = t.transactions_valide + t.transactions_invalide;
        const rate = total ? ((t.transactions_valide / total) * 100).toFixed(2) : 0;
        return `<tr>
            <td>${t.base_de_donnees}</td>
            <td>${formatNumber(t.transactions_valide)}</td>
            <td>${formatNumber(t.transactions_invalide)}</td>
            <td>${rate}%</td>
        </tr>`;
    }).join('');
}

function updateTablesTable(data) {
    const tbody = document.querySelector('#tablesTable tbody');
    if (!data || data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="empty-state">Aucune donnée</td></tr>';
        return;
    }
    tbody.innerHTML = data.slice(0, 20).map(t => `<tr>
        <td>${t.table}</td>
        <td>${formatNumber(t.lecture_seq)}</td>
        <td>${formatNumber(t.lecture_index)}</td>
        <td>${formatNumber(t.lecture_seq + t.lecture_index)}</td>
    </tr>`).join('');
}

function updateIndexesTable(data) {
    const tbody = document.querySelector('#indexesTable tbody');
    if (!data || data.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3" class="empty-state">Aucune donnée</td></tr>';
        return;
    }
    tbody.innerHTML = data.slice(0, 20).map(i => `<tr>
        <td>${i.index}</td>
        <td>${formatNumber(i.lecture_index)}</td>
        <td>${formatNumber(i.tuples_lus)}</td>
    </tr>`).join('');
}

// ----------------- Docker Grid -----------------
function updateContainersGrid(containers) {
    const grid = document.getElementById('containersGrid');
    if (!containers || containers.length === 0) {
        grid.innerHTML = '<div class="empty-state">Aucun conteneur trouvé</div>';
        return;
    }
    grid.innerHTML = containers.map(c => {
        const state = c.state || c.status;
        const statusClass = getContainerStatusClass(state);
        const statusText = getContainerStatusText(state);
        return `
        <div class="container-card">
            <div class="container-header">
                <div class="container-name">${escapeHtml(c.name)}</div>
                <span class="status-badge ${statusClass}">${statusText}</span>
            </div>
            <div class="container-info">
                <div class="info-row"><span class="info-label">ID</span><span class="info-value">${c.id}</span></div>
                <div class="info-row"><span class="info-label">Image</span><span class="info-value">${escapeHtml(c.image || 'N/A')}</span></div>
                <div class="info-row"><span class="info-label">État</span><span class="info-value">${escapeHtml(c.status || 'N/A')}</span></div>
            </div>
            <div class="container-actions">
                <button class="btn btn-start" onclick="startContainer('${c.id}')" ${state === 'running' ? 'disabled' : ''}>▶ Démarrer</button>
                <button class="btn btn-stop" onclick="stopContainer('${c.id}')" ${state !== 'running' ? 'disabled' : ''}>⏹ Arrêter</button>
                <button class="btn btn-restart" onclick="restartContainer('${c.id}')" ${state !== 'running' ? 'disabled' : ''}>↻ Redémarrer</button>
            </div>
        </div>`;
    }).join('');
}

function getContainerStatusClass(state) {
    const map = {
        running: 'status-running',
        exited: 'status-stopped',
        stopped: 'status-stopped',
        paused: 'status-paused',
        restarting: 'status-restarting',
        dead: 'status-error',
        created: 'status-created'
    };
    return map[state?.toLowerCase()] || 'status-unknown';
}

function getContainerStatusText(state) {
    const map = {
        running: 'En cours',
        exited: 'Arrêté',
        stopped: 'Arrêté',
        paused: 'En pause',
        restarting: 'Redémarrage',
        dead: 'Mort',
        created: 'Créé'
    };
    return map[state?.toLowerCase()] || 'Inconnu';
}

// ----------------- Docker Actions -----------------
async function startContainer(id) {
    await dockerAction('start', id);
}

async function stopContainer(id) {
    await dockerAction('stop', id);
}

async function restartContainer(id) {
    await dockerAction('restart', id);
}

async function dockerAction(action, id) {
    try {
        showNotification(`${action.charAt(0).toUpperCase() + action.slice(1)} du conteneur...`, 'info');
        const fd = new FormData();
        fd.append('containerID', id);
        const res = await fetch(`${API_BASE}/${action}`, {method: 'POST', body: fd});
        const result = await res.json();
        if (res.ok) {
            showNotification(result.message, 'success');
            setTimeout(initDockerWS, 1000);
        } else {
            showNotification(result.erreur, 'error');
        }
    } catch (e) {
        console.error(e);
        showNotification('Erreur de connexion au serveur', 'error');
    }
}

// ----------------- Notifications -----------------
function showNotification(msg, type = 'info') {
    let container = document.getElementById('notificationContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'notificationContainer';
        container.style = 'position:fixed;top:20px;right:20px;z-index:10000;display:flex;flex-direction:column;gap:10px;';
        document.body.appendChild(container);
    }
    const notif = document.createElement('div');
    notif.textContent = msg;
    notif.style = `padding:12px 20px;border-radius:8px;background:${
        type === 'success' ? '#10b981' : type === 'error' ? '#ef4444' : '#3b82f6'
    };color:white;box-shadow:0 4px 6px rgba(0,0,0,0.1);animation:slideIn 0.3s ease-out;max-width:300px;`;
    container.appendChild(notif);
    setTimeout(() => {
        notif.style.animation = 'slideOut 0.3s ease-out';
        setTimeout(() => notif.remove(), 300);
    }, 3000);
}

// ----------------- Utils -----------------
function formatDate(d) {
    if (!d || d === '0001-01-01T00:00:00Z') return '-';
    return new Date(d).toLocaleString('fr-FR');
}

function formatNumber(n) {
    return (n ?? 0).toLocaleString('fr-FR');
}

function escapeHtml(t) {
    if (!t) return '';
    const d = document.createElement('div');
    d.textContent = t;
    return d.innerHTML;
}

// ----------------- Initialisation -----------------
document.addEventListener('DOMContentLoaded', () => {
    initCharts();
    initMetricsWS();
});
