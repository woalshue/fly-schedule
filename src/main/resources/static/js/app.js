const API_BASE = '';
let currentConversationId = null;
let currentModel = 'gemini';
let currentMode = 'toolcalling';

document.addEventListener('DOMContentLoaded', () => {
    setupEventListeners();
});

function setupEventListeners() {
    document.getElementById('newChatBtn').addEventListener('click', startNewChat);
    document.getElementById('sendBtn').addEventListener('click', sendMessage);
    document.getElementById('messageInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    });
    document.getElementById('modelSelect').addEventListener('change', (e) => {
        currentModel = e.target.value;
    });
    document.getElementById('modeSelect').addEventListener('change', (e) => {
        currentMode = e.target.value;
        updateModeUI();
    });

    // 메인 탭 전환
    document.querySelectorAll('.main-tab').forEach(tab => {
        tab.addEventListener('click', () => switchMainTab(tab.dataset.tab));
    });

    // 폼 검색
    document.getElementById('formSearchBtn').addEventListener('click', sendFormSearch);
}

// 메인 탭 전환 (AI 검색 / 직접 검색)
function switchMainTab(tabName) {
    document.querySelectorAll('.main-tab').forEach(tab => {
        tab.classList.toggle('active', tab.dataset.tab === tabName);
    });

    document.getElementById('aiTabContent').classList.toggle('hidden', tabName !== 'ai');
    document.getElementById('formTabContent').classList.toggle('hidden', tabName !== 'form');

    // AI 검색 탭일 때만 헤더 컨트롤(모드/모델 선택, 새 대화) 표시
    document.getElementById('aiHeaderControls').classList.toggle('hidden', tabName !== 'ai');
}

function updateModeUI() {
    const welcomeDesc = document.getElementById('welcomeDesc');
    const exampleChips = document.getElementById('exampleChips');

    if (currentMode === 'orchestration') {
        welcomeDesc.textContent = '조건을 한 번에 담아서 검색해보세요. 대화 문맥은 유지되지 않아요.';
        exampleChips.innerHTML = `
            <div class="example-chip" onclick="fillInput('내일 광주에서 제주 가는 항공편 알려줘')">내일 광주 → 제주</div>
            <div class="example-chip" onclick="fillInput('내일 광주에서 제주 14시 이후 항공편 알려줘')">14시 이후 필터</div>
            <div class="example-chip" onclick="fillInput('내일 광주에서 제주 5만원 이하 항공편 알려줘')">5만원 이하 필터</div>
            <div class="example-chip" onclick="fillInput('내일 광주에서 제주 14시 이후 5만원 이하 항공편 알려줘')">복합 조건</div>
        `;
    } else {
        welcomeDesc.textContent = '대화하듯 자연스럽게 항공편을 검색해보세요.';
        exampleChips.innerHTML = `
            <div class="example-chip" onclick="fillInput('내일 광주에서 제주 가는 항공편 알려줘')">내일 광주 → 제주</div>
            <div class="example-chip" onclick="fillInput('14시 이후 것만 보여줘')">14시 이후 필터</div>
            <div class="example-chip" onclick="fillInput('5만원 이하 것만 보여줘')">5만원 이하 필터</div>
        `;
    }
}

function startNewChat() {
    currentConversationId = null;
    const messagesEl = document.getElementById('messages');
    messagesEl.innerHTML = '';

    const welcome = document.createElement('div');
    welcome.className = 'welcome-message';
    welcome.id = 'welcomeMessage';

    const isOrchestration = currentMode === 'orchestration';
    welcome.innerHTML = `
        <div class="welcome-icon">✈️</div>
        <h2>안녕하세요!</h2>
        <p id="welcomeDesc">${isOrchestration
        ? '조건을 한 번에 담아서 검색해보세요. 대화 문맥은 유지되지 않아요.'
        : '대화하듯 자연스럽게 항공편을 검색해보세요.'}</p>
        <div class="examples" id="exampleChips">
            ${isOrchestration ? `
                <div class="example-chip" onclick="fillInput('내일 광주에서 제주 가는 항공편 알려줘')">내일 광주 → 제주</div>
                <div class="example-chip" onclick="fillInput('내일 광주에서 제주 14시 이후 항공편 알려줘')">14시 이후 필터</div>
                <div class="example-chip" onclick="fillInput('내일 광주에서 제주 5만원 이하 항공편 알려줘')">5만원 이하 필터</div>
                <div class="example-chip" onclick="fillInput('내일 광주에서 제주 14시 이후 5만원 이하 항공편 알려줘')">복합 조건</div>
            ` : `
                <div class="example-chip" onclick="fillInput('내일 광주에서 제주 가는 항공편 알려줘')">내일 광주 → 제주</div>
                <div class="example-chip" onclick="fillInput('14시 이후 것만 보여줘')">14시 이후 필터</div>
                <div class="example-chip" onclick="fillInput('5만원 이하 것만 보여줘')">5만원 이하 필터</div>
            `}
        </div>
    `;
    messagesEl.appendChild(welcome);
}

function fillInput(text) {
    const input = document.getElementById('messageInput');
    input.value = text;
    input.focus();
}

async function sendMessage() {
    const input = document.getElementById('messageInput');
    const message = input.value.trim();
    if (!message) return;

    input.value = '';
    document.getElementById('sendBtn').disabled = true;

    appendMessage('user', message);
    const loadingEl = showLoading();

    try {
        if (currentMode === 'toolcalling') {
            await sendToolCallingMessage(message, loadingEl);
        } else {
            await sendOrchestrationMessage(message, loadingEl);
        }
    } catch (e) {
        loadingEl.remove();
        appendMessage('assistant', '오류가 발생했습니다. 다시 시도해주세요.');
        console.error('메시지 전송 실패:', e);
    } finally {
        document.getElementById('sendBtn').disabled = false;
    }
}

async function sendToolCallingMessage(message, loadingEl) {
    const url = currentModel === 'gemini'
        ? `${API_BASE}/api/chat/gemini`
        : `${API_BASE}/api/chat/ollama`;

    const params = new URLSearchParams({
        question: message,
        ...(currentConversationId && {conversationId: currentConversationId})
    });

    const response = await fetch(`${url}?${params}`);
    const data = await response.json();

    if (data.conversationId) {
        currentConversationId = data.conversationId;
    }

    loadingEl.remove();
    appendMessage('assistant', data.answer);
}

async function sendOrchestrationMessage(message, loadingEl) {
    const response = await fetch(`${API_BASE}/api/nl-search/search`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({message, model: currentModel})
    });

    const data = await response.json();
    loadingEl.remove();

    if (data.success) {
        appendMessage('assistant', formatFlightResult(data.data));
    } else {
        appendMessage('assistant', data.message || '검색 결과가 없습니다.');
    }
}

// 직접 검색(폼) 전송
async function sendFormSearch() {
    const departure = document.getElementById('formDeparture').value.trim();
    const arrival = document.getElementById('formArrival').value.trim();
    const date = document.getElementById('formDate').value.trim() || '내일';
    const afterTime = document.getElementById('formAfterTime').value || null;
    const beforeTime = document.getElementById('formBeforeTime').value || null;
    const minPriceVal = document.getElementById('formMinPrice').value;
    const maxPriceVal = document.getElementById('formMaxPrice').value;
    const minPrice = minPriceVal ? parseInt(minPriceVal, 10) : null;
    const maxPrice = maxPriceVal ? parseInt(maxPriceVal, 10) : null;

    if (!departure || !arrival) {
        alert('출발지와 도착지를 입력해주세요.');
        return;
    }

    const searchBtn = document.getElementById('formSearchBtn');
    const resultsEl = document.getElementById('formResults');

    searchBtn.disabled = true;
    resultsEl.innerHTML = `
        <div class="loading">
            <span></span><span></span><span></span>
        </div>
    `;

    try {
        const response = await fetch(`${API_BASE}/api/flight-search/search`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                departure, arrival, date, afterTime, beforeTime, minPrice, maxPrice
            })
        });

        const data = await response.json();

        if (data.success) {
            renderFormResults(data.data);
        } else {
            resultsEl.innerHTML = `<div class="form-results-placeholder">${data.message || '검색 결과가 없습니다.'}</div>`;
        }
    } catch (e) {
        resultsEl.innerHTML = `<div class="form-results-placeholder">오류가 발생했습니다. 다시 시도해주세요.</div>`;
        console.error('폼 검색 실패:', e);
    } finally {
        searchBtn.disabled = false;
    }
}

// 폼 검색 결과 렌더링
function renderFormResults(data) {
    const resultsEl = document.getElementById('formResults');

    if (!data || Object.keys(data).length === 0) {
        resultsEl.innerHTML = `<div class="form-results-placeholder">항공편을 찾을 수 없습니다.</div>`;
        return;
    }

    let html = '';

    for (const [airline, flights] of Object.entries(data)) {
        html += `<div class="airline-group"><h3>${escapeHtml(airline)}</h3>`;

        flights.forEach(f => {
            const dep = f.depPlandTime.substring(8, 12);
            const arr = f.arrPlandTime.substring(8, 12);
            const depTime = `${dep.substring(0, 2)}:${dep.substring(2, 4)}`;
            const arrTime = `${arr.substring(0, 2)}:${arr.substring(2, 4)}`;
            const price = f.economyCharge > 0
                ? `${f.economyCharge.toLocaleString()}원`
                : '요금 정보 없음';

            html += `
                <div class="flight-item">
                    <span class="flight-id">${escapeHtml(f.vihicleId)}</span>
                    <span>${depTime} → ${arrTime}</span>
                    <span class="flight-price">${price}</span>
                </div>
            `;
        });

        html += `</div>`;
    }

    resultsEl.innerHTML = html;
}

function formatFlightResult(data) {
    if (!data || Object.keys(data).length === 0) {
        return '항공편을 찾을 수 없습니다.';
    }

    let result = '';
    for (const [airline, flights] of Object.entries(data)) {
        result += `**${airline}**\n`;
        flights.forEach(f => {
            const dep = f.depPlandTime.substring(8, 12);
            const arr = f.arrPlandTime.substring(8, 12);
            const depTime = `${dep.substring(0, 2)}:${dep.substring(2, 4)}`;
            const arrTime = `${arr.substring(0, 2)}:${arr.substring(2, 4)}`;
            const price = f.economyCharge > 0
                ? `${f.economyCharge.toLocaleString()}원`
                : '요금 정보 없음';
            result += `  • ${f.vihicleId} (${depTime} → ${arrTime}) ${price}\n`;
        });
        result += '\n';
    }
    return result.trim();
}

function appendMessage(role, content) {
    const messagesEl = document.getElementById('messages');

    const welcome = messagesEl.querySelector('.welcome-message');
    if (welcome) welcome.remove();

    const messageEl = document.createElement('div');
    messageEl.className = `message ${role}`;

    const time = new Date().toLocaleTimeString('ko-KR', {hour: '2-digit', minute: '2-digit'});

    messageEl.innerHTML = `
        <div class="message-bubble">${formatMessage(content)}</div>
        <div class="message-time">${time}</div>
    `;

    messagesEl.appendChild(messageEl);
    scrollToBottom();
}

function formatMessage(text) {
    return escapeHtml(text)
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>');
}

function showLoading() {
    const messagesEl = document.getElementById('messages');
    const welcome = messagesEl.querySelector('.welcome-message');
    if (welcome) welcome.remove();

    const loadingEl = document.createElement('div');
    loadingEl.className = 'message assistant';
    loadingEl.innerHTML = `
        <div class="loading">
            <span></span><span></span><span></span>
        </div>
    `;
    messagesEl.appendChild(loadingEl);
    scrollToBottom();
    return loadingEl;
}

function scrollToBottom() {
    const messagesEl = document.getElementById('messages');
    messagesEl.scrollTop = messagesEl.scrollHeight;
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.appendChild(document.createTextNode(text));
    return div.innerHTML;
}