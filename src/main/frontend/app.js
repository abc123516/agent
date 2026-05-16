/* ========================================
   硅谷小智 - 北京协和医院智能客服 前端逻辑
   ======================================== */

// ---------- 配置 ----------
const CONFIG = {
  // 后端 API 地址（开发时指向 Spring Boot 后端）
  API_BASE: 'http://localhost:8080',
  CHAT_ENDPOINT: '/xiaozhi/chat',
  STORAGE_KEY: 'xiaozhi_memory_id',
};

// ---------- DOM 引用 ----------
const $ = (sel) => document.querySelector(sel);

const elements = {
  messagesContainer: $('#messagesContainer'),
  welcomeMessage: $('#welcomeMessage'),
  messageInput: $('#messageInput'),
  btnSend: $('#btnSend'),
  btnNewChat: $('#btnNewChat'),
  btnExport: $('#btnExport'),
  sessionId: $('#sessionId'),
  statusIndicator: $('.status-indicator'),
};

// ---------- 状态 ----------
let isWaiting = false;

// ---------- 会话管理 ----------
function getMemoryId() {
  let id = localStorage.getItem(CONFIG.STORAGE_KEY);
  if (!id) {
    id = Date.now();
    localStorage.setItem(CONFIG.STORAGE_KEY, id);
  }
  return parseInt(id, 10);
}

function resetMemoryId() {
  localStorage.removeItem(CONFIG.STORAGE_KEY);
  const newId = getMemoryId();
  elements.sessionId.textContent = newId;
  return newId;
}

function updateSessionDisplay() {
  elements.sessionId.textContent = getMemoryId();
}

// ---------- 简单 Markdown 渲染 ----------
function renderMarkdown(text) {
  // 转义 HTML
  let html = text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');

  // 代码块
  html = html.replace(/```(\w*)\n([\s\S]*?)```/g, '<pre><code>$2</code></pre>');

  // 行内代码
  html = html.replace(/`([^`]+)`/g, '<code>$1</code>');

  // 粗体
  html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');

  // 斜体
  html = html.replace(/\*(.+?)\*/g, '<em>$1</em>');

  // 无序列表项
  html = html.replace(/^(\s*)[-*]\s+(.+)$/gm, '$1<li>$2</li>');

  // 有序列表项
  html = html.replace(/^(\s*)\d+\.\s+(.+)$/gm, '$1<li>$2</li>');

  // 把连续的 <li> 包进 <ul>
  html = html.replace(/((?:<li>.*<\/li>\n?)+)/g, '<ul>$1</ul>');

  // 标题
  html = html.replace(/^### (.+)$/gm, '<h4>$1</h4>');
  html = html.replace(/^## (.+)$/gm, '<h3>$1</h3>');
  html = html.replace(/^# (.+)$/gm, '<h2>$1</h2>');

  // 换行
  html = html.replace(/\n\n/g, '</p><p>');
  html = html.replace(/\n/g, '<br>');

  // 段落包裹
  if (!html.startsWith('<')) {
    html = '<p>' + html + '</p>';
  } else {
    html = '<p>' + html + '</p>';
  }

  return html;
}

// ---------- 复制功能 ----------
function addCopyButton(bubbleWrap, getContent) {
  const btn = document.createElement('button');
  btn.className = 'btn-copy';
  btn.title = '复制';
  btn.innerHTML = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>';

  btn.addEventListener('click', async (e) => {
    e.stopPropagation();
    const text = getContent();
    try {
      await navigator.clipboard.writeText(text);
      btn.innerHTML = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="20 6 9 17 4 12"/></svg>';
      btn.classList.add('copied');
      setTimeout(() => {
        btn.innerHTML = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>';
        btn.classList.remove('copied');
      }, 1500);
    } catch {
      btn.textContent = '!';
      setTimeout(() => {
        btn.innerHTML = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>';
      }, 1500);
    }
  });

  bubbleWrap.appendChild(btn);
  return btn;
}

// ---------- 消息渲染 ----------
function createMessageElement(role, content, isError) {
  const div = document.createElement('div');
  div.className = `message ${role}${isError ? ' error' : ''}`;

  const avatar = document.createElement('div');
  avatar.className = 'message-avatar';
  avatar.textContent = role === 'user' ? '👤' : '🤖';

  const bubbleWrap = document.createElement('div');
  bubbleWrap.className = 'bubble-wrap';

  const bubble = document.createElement('div');
  bubble.className = 'message-bubble';

  if (role === 'ai' && !isError) {
    bubble.innerHTML = renderMarkdown(content);
  } else {
    bubble.textContent = content;
  }

  const time = document.createElement('div');
  time.className = 'message-time';
  time.textContent = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });

  bubbleWrap.appendChild(bubble);
  bubbleWrap.appendChild(time);
  div.appendChild(avatar);
  div.appendChild(bubbleWrap);

  // 复制按钮
  const rawContent = content;
  addCopyButton(bubbleWrap, () => rawContent);

  return div;
}

function addMessage(role, content, isError) {
  hideWelcome();
  const msg = createMessageElement(role, content, isError);
  elements.messagesContainer.appendChild(msg);
  scrollToBottom();
  return msg;
}

function hideWelcome() {
  if (elements.welcomeMessage) {
    elements.welcomeMessage.style.display = 'none';
  }
}

// ---------- 打字指示器 ----------
function createTypingIndicator() {
  const div = document.createElement('div');
  div.className = 'message ai';
  div.id = 'typingIndicator';

  const avatar = document.createElement('div');
  avatar.className = 'message-avatar';
  avatar.textContent = '🤖';

  const bubble = document.createElement('div');
  bubble.className = 'message-bubble';

  const dots = document.createElement('div');
  dots.className = 'typing-indicator';
  dots.innerHTML = '<span></span><span></span><span></span>';

  bubble.appendChild(dots);
  div.appendChild(avatar);
  div.appendChild(bubble);

  return div;
}

function showTyping() {
  hideWelcome();
  const indicator = createTypingIndicator();
  elements.messagesContainer.appendChild(indicator);
  scrollToBottom();
  setStatus('thinking', '思考中...');
}

function hideTyping() {
  const indicator = document.getElementById('typingIndicator');
  if (indicator) indicator.remove();
  setStatus('online', 'AI 在线');
}

function setStatus(state, text) {
  elements.statusIndicator.className = `status-indicator ${state}`;
  elements.statusIndicator.textContent = text;
}

// ---------- 滚动 ----------
function scrollToBottom() {
  elements.messagesContainer.scrollTop = elements.messagesContainer.scrollHeight;
}

// ---------- API 调用 ----------
async function sendMessage(message) {
  if (isWaiting || !message.trim()) return;

  isWaiting = true;
  elements.btnSend.disabled = true;
  elements.messageInput.disabled = true;

  addMessage('user', message.trim());
  elements.messageInput.value = '';
  autoResizeTextarea();
  showTyping();

  try {
    const response = await fetch(CONFIG.API_BASE + CONFIG.CHAT_ENDPOINT, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        memoryId: getMemoryId(),
        message: message.trim(),
      }),
    });

    if (!response.ok) {
      hideTyping();
      throw new Error(`服务器错误 (${response.status})`);
    }

    // 流式读取
    hideTyping();
    const reader = response.body.getReader();
    const decoder = new TextDecoder('utf-8');
    let fullText = '';
    let aiMsgEl = null;

    while (true) {
      const { done, value } = await reader.read();
      if (done) break;

      const chunk = decoder.decode(value, { stream: true });
      fullText += chunk;

      if (!aiMsgEl) {
        hideWelcome();
        aiMsgEl = createStreamingMessageElement('ai', fullText);
        elements.messagesContainer.appendChild(aiMsgEl);
      } else {
        updateStreamingBubble(aiMsgEl, fullText);
      }
      scrollToBottom();
    }

    if (!fullText) {
      addMessage('ai', '抱歉，我暂时无法回答这个问题，请稍后重试。', true);
    }
  } catch (err) {
    hideTyping();
    if (err.message.includes('Failed to fetch') || err.name === 'TypeError') {
      addMessage('ai', '网络连接失败，请检查后端服务是否已启动。', true);
    } else {
      addMessage('ai', `出错了：${err.message}`, true);
    }
  } finally {
    isWaiting = false;
    elements.btnSend.disabled = false;
    elements.messageInput.disabled = false;
    elements.messageInput.focus();
  }
}

function createStreamingMessageElement(role, content) {
  const div = document.createElement('div');
  div.className = `message ${role}`;

  const avatar = document.createElement('div');
  avatar.className = 'message-avatar';
  avatar.textContent = '🤖';

  const bubbleWrap = document.createElement('div');
  bubbleWrap.className = 'bubble-wrap';

  const bubble = document.createElement('div');
  bubble.className = 'message-bubble';
  bubble.innerHTML = renderMarkdown(content);

  const time = document.createElement('div');
  time.className = 'message-time';
  time.textContent = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });

  bubbleWrap.appendChild(bubble);
  bubbleWrap.appendChild(time);
  div.appendChild(avatar);
  div.appendChild(bubbleWrap);

  // 复制按钮——读取最终内容
  addCopyButton(bubbleWrap, () => bubble.textContent || '');

  return div;
}

function updateStreamingBubble(el, fullText) {
  const bubble = el.querySelector('.message-bubble');
  if (bubble) {
    bubble.innerHTML = renderMarkdown(fullText);
  }
}

// ---------- 事件处理 ----------
function handleSend() {
  const message = elements.messageInput.value;
  sendMessage(message);
}

elements.btnSend.addEventListener('click', handleSend);

elements.messageInput.addEventListener('keydown', (e) => {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault();
    handleSend();
  }
});

// 自动调整 textarea 高度
function autoResizeTextarea() {
  const el = elements.messageInput;
  el.style.height = 'auto';
  el.style.height = Math.min(el.scrollHeight, 120) + 'px';
}

elements.messageInput.addEventListener('input', autoResizeTextarea);

// 导出会话记录
async function exportChatHistory() {
  const memoryId = getMemoryId();
  try {
    const response = await fetch(CONFIG.API_BASE + '/xiaozhi/export/' + memoryId);
    if (!response.ok) {
      alert('导出失败，请稍后重试');
      return;
    }
    const blob = await response.blob();
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'chat-' + memoryId + '.txt';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  } catch {
    alert('导出失败，请检查网络连接');
  }
}

elements.btnExport.addEventListener('click', exportChatHistory);

// 新对话
elements.btnNewChat.addEventListener('click', () => {
  if (isWaiting) return;

  // 清空消息
  elements.messagesContainer.innerHTML = `
    <div class="welcome-message" id="welcomeMessage">
      <div class="welcome-icon">🤖</div>
      <h3>您好，我是硅谷小智</h3>
      <p>北京协和医院智能客服，很高兴为您服务！</p>
      <p>请告诉我您的需求，我会尽力帮助您。</p>
    </div>
  `;
  elements.welcomeMessage = $('#welcomeMessage');
  resetMemoryId();
  elements.messageInput.value = '';
  elements.messageInput.focus();
});

// ---------- 初始化 ----------
function init() {
  updateSessionDisplay();
  elements.messageInput.focus();
}

init();
