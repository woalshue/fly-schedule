const API_BASE = '';
let currentConversationId = null;
let currentModel = 'gemini';

// 초기화
document.addEventListener('DOMContentLoaded', () => {
    loadConversations();
    setupEventListeners();
});

function setupEventListeners() {
    // 새 대화 버튼
    document.getElementById('newChatBtn').addEventListener('click', startNewChat);

    // 전송 버튼
    document.getElementById('sendBtn').addEventListener('click', sendMessage);

    // 엔터키 전송
    document.getElementById('messageInput').addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            sendMessage();
        }
    });

    // 모델 선택
    document.getElementById('modelSelect').addEventListener('change', (e) => {
        currentModel = e.target.value;
    });
}

// 대화 목록 로드
async function loadConversations() {
    try {
        const response = await fetch(`${API_BASE}/api/conversations`);
        const conversations = await response.json();

        const list = document.getElementById('conversationList');
        list.innerHTML = '';

        conversations.forEach(conv => {
            const item = document.createElement('div');
            item.className = 'conversation-item' + (conv.conversationId === currentConversationId ? ' active' : '');
            item.textContent = conv.title;
            item.addEventListener('click', () => loadConversation(conv.conversationId));
            list.appendChild(item);
        });
    } catch (e) {
        console.error('대화 목록 로드 실패:', e);
    }
}

// 특정 대화 로드
async function loadConversation(conversationId) {
    try {
        const response = await fetch(`${API_BASE}/api/conversations/${conversationId}`);
        const conversation = await response.json();

        currentConversationId = conversationId;

        // 메시지 렌더링
        const messagesEl = document.getElementById('messages');
        messagesEl.innerHTML = '';

        conversation.messages.forEach(msg => {
            appendMessage(msg.role, msg.content, msg.timestamp);
        });

        // 사이드바 활성화
        loadConversations();

        scrollToBottom();
    } catch (e) {
        console.error('대화 로드 실패:', e);
    }
}

// 새 대화 시작
function startNewChat() {
    currentConversationId = null;
    document.getElementById('messages').innerHTML = `
        <div class="welcome-message">
            <p>안녕하세요! 항공편 검색을 도와드릴게요.</p>
            <p>예시: "내일 광주에서 제주 가는 항공편 알려줘"</p>
        </div>
    `;

    // 사이드바 활성화 해제
    document.querySelectorAll('.conversation-item').forEach(el => {
        el.classList.remove('active');
    });
}

// 메시지 전송
async function sendMessage() {
    const input = document.getElementById('messageInput');
    const message = input.value.trim();

    if (!message) return;

    input.value = '';
    document.getElementById('sendBtn').disabled = true;

    // 사용자 메시지 렌더링
    appendMessage('user', message);

    // 로딩 표시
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

        // conversationId 업데이트
        if (data.conversationId) {
            currentConversationId = data.conversationId;
        }

        // 로딩 제거 후 응답 렌더링
        loadingEl.remove();
        appendMessage('assistant', data.answer);

        // 대화 목록 갱신
        loadConversations();

    } catch (e) {
        loadingEl.remove();
        appendMessage('assistant', '오류가 발생했습니다. 다시 시도해주세요.');
        console.error('메시지 전송 실패:', e);
    } finally {
        document.getElementById('sendBtn').disabled = false;
    }

    scrollToBottom();
}

// 메시지 렌더링
function appendMessage(role, content, timestamp) {
    const messagesEl = document.getElementById('messages');

    // 웰컴 메시지 제거
    const welcome = messagesEl.querySelector('.welcome-message');
    if (welcome) welcome.remove();

    const messageEl = document.createElement('div');
    messageEl.className = `message ${role}`;

    const time = timestamp
        ? new Date(timestamp).toLocaleTimeString('ko-KR', {hour: '2-digit', minute: '2-digit'})
        : new Date().toLocaleTimeString('ko-KR', {hour: '2-digit', minute: '2-digit'});

    messageEl.innerHTML = `
        <div class="message-bubble">${escapeHtml(content)}</div>
        <div class="message-time">${time}</div>
    `;

    messagesEl.appendChild(messageEl);
    scrollToBottom();
}

// 로딩 표시
function showLoading() {
    const messagesEl = document.getElementById('messages');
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