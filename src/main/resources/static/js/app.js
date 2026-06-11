const API_BASE = '';
let currentConversationId = null;
let currentModel = 'gemini';

// 초기화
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
}

// 새 대화 시작
function startNewChat() {
    currentConversationId = null;
    document.getElementById('messages').innerHTML = `
        <div class="welcome-message">
            <div class="welcome-icon">✈️</div>
            <h2>안녕하세요!</h2>
            <p>항공편 검색을 도와드릴게요.</p>
            <div class="examples">
                <div class="example-chip" onclick="fillInput('내일 광주에서 제주 가는 항공편 알려줘')">내일 광주 → 제주</div>
                <div class="example-chip" onclick="fillInput('14시 이후 광주에서 제주 가는 항공편 보여줘')">14시 이후 필터</div>
                <div class="example-chip" onclick="fillInput('5만원 이하 광주에서 제주 가는 항공편 보여줘')">5만원 이하 필터</div>
            </div>
        </div>
    `;
}

// 예시 칩 클릭 시 입력창 채우기
function fillInput(text) {
    const input = document.getElementById('messageInput');
    input.value = text;
    input.focus();
}

// 메시지 전송
async function sendMessage() {
    const input = document.getElementById('messageInput');
    const message = input.value.trim();

    if (!message) return;

    input.value = '';
    document.getElementById('sendBtn').disabled = true;

    appendMessage('user', message);

    const loadingEl = showLoading();

    try {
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

    } catch (e) {
        loadingEl.remove();
        appendMessage('assistant', '오류가 발생했습니다. 다시 시도해주세요.');
        console.error('메시지 전송 실패:', e);
    } finally {
        document.getElementById('sendBtn').disabled = false;
    }
}

// 메시지 렌더링
function appendMessage(role, content, timestamp) {
    const messagesEl = document.getElementById('messages');

    const welcome = messagesEl.querySelector('.welcome-message');
    if (welcome) welcome.remove();

    const messageEl = document.createElement('div');
    messageEl.className = `message ${role}`;

    const time = timestamp
        ? new Date(timestamp).toLocaleTimeString('ko-KR', {hour: '2-digit', minute: '2-digit'})
        : new Date().toLocaleTimeString('ko-KR', {hour: '2-digit', minute: '2-digit'});

    messageEl.innerHTML = `
        <div class="message-bubble">${formatMessage(content)}</div>
        <div class="message-time">${time}</div>
    `;

    messagesEl.appendChild(messageEl);
    scrollToBottom();
}

// 메시지 포맷팅 (마크다운 볼드, 줄바꿈 처리)
function formatMessage(text) {
    return escapeHtml(text)
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>');
}

// 로딩 표시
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