<template>
  <div class="ai-consult-container">
    <!-- 顶部标题栏 -->
    <div class="chat-header">
      <div class="header-left">
        <svg-icon icon-class="ai-bot" class="ai-icon" />
        <span class="header-title">小智 · AI护理咨询助手</span>
        <el-tag size="small" type="info" class="status-tag">
          {{ apiConfigured ? 'LLM 在线' : '本地模式' }}
        </el-tag>
      </div>
      <div class="header-right">
        <el-button link type="primary" @click="handleClear" :disabled="messages.length === 0">
          <el-icon><Delete /></el-icon> 清空对话
        </el-button>
      </div>
    </div>

    <!-- 消息区域 -->
    <div ref="msgContainer" class="chat-messages" @scroll="handleScroll">
      <!-- 欢迎提示 -->
      <div v-if="messages.length === 0" class="welcome-section">
        <div class="welcome-icon">
          <svg-icon icon-class="ai-bot" />
        </div>
        <h2>你好，我是小智 👋</h2>
        <p class="welcome-desc">专业的护理咨询AI助手，随时为你解答护理相关问题</p>
        <div class="quick-questions">
          <p class="quick-title">你可以这样问我：</p>
          <el-tag
            v-for="(q, i) in quickQuestions"
            :key="i"
            class="quick-tag"
            type=""
            @click="handleQuick(q)"
          >
            {{ q }}
          </el-tag>
        </div>
      </div>

      <!-- 消息气泡 -->
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message-row', msg.role === 'user' ? 'message-user' : 'message-ai']"
      >
        <div class="message-avatar">
          <img v-if="msg.role === 'user'" :src="userAvatar" class="avatar-img" />
          <svg-icon v-else icon-class="ai-bot" class="ai-avatar-icon" />
        </div>
        <div class="message-body">
          <div class="message-sender">{{ msg.role === 'user' ? '我' : '小智' }}</div>
          <div class="message-bubble" :class="msg.role === 'user' ? 'bubble-user' : 'bubble-ai'">
            <div class="message-text" v-html="formatContent(msg.content)"></div>
          </div>
          <div class="message-time">{{ msg.createTime || '' }}</div>
        </div>
      </div>

      <!-- 加载动画 -->
      <div v-if="loading" class="message-row message-ai">
        <div class="message-avatar">
          <svg-icon icon-class="ai-bot" class="ai-avatar-icon" />
        </div>
        <div class="message-body">
          <div class="message-sender">小智</div>
          <div class="message-bubble bubble-ai">
            <div class="typing-dots">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部输入区 -->
    <div class="chat-input-area">
      <el-input
        v-model="inputText"
        type="textarea"
        :rows="2"
        placeholder="输入你的问题，按 Enter 发送，Shift+Enter 换行..."
        resize="none"
        class="chat-input"
        :disabled="loading"
        @keydown.enter.exact="handleSend"
      />
      <el-button
        type="primary"
        :disabled="!inputText.trim() || loading"
        class="send-btn"
        @click="handleSend"
      >
        <el-icon><Promotion /></el-icon> 发送
      </el-button>
    </div>
  </div>
</template>

<script setup name="AiConsult">
import { sendMessage, getHistory, clearHistory } from '@/api/aiconsult/aiconsult'
import defAva from '@/assets/images/profile.jpg'
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()

// 用户头像
const userAvatar = computed(() => userStore.avatar || defAva)

// 消息列表
const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const msgContainer = ref(null)
const apiConfigured = ref(false)

// 快捷问题
const quickQuestions = [
  '压疮的预防和护理要点？',
  '如何预防患者跌倒？',
  '护理等级是如何划分的？',
  '给药安全管理有哪些要点？',
  '如何制定护理计划？'
]

// 初始化加载历史消息
onMounted(async () => {
  try {
    const res = await getHistory()
    if (res.data && res.data.length > 0) {
      messages.value = res.data
      // 检查是否配置了LLM（通过消息回复判断）
      const hasLong = res.data.some(m =>
        m.role === 'assistant' && m.content && m.content.length > 100)
      apiConfigured.value = hasLong
    }
    scrollToBottom()
  } catch (e) {
    console.log('加载历史消息失败，可能是首次使用')
  }
})

// 监听消息变化，自动滚动
watch(() => messages.value.length, () => {
  nextTick(() => scrollToBottom())
})

// 发送消息
async function handleSend() {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  // 立即显示用户消息
  messages.value.push({
    role: 'user',
    content: text,
    createTime: new Date().toLocaleTimeString()
  })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const res = await sendMessage({ content: text })
    if (res.data) {
      // 添加AI回复
      messages.value.push({
        role: 'assistant',
        content: res.data.content,
        createTime: res.data.createTime || ''
      })
    }
  } catch (e) {
    proxy.$modal.msgError('发送失败，请稍后重试')
    console.error(e)
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

// 快捷提问
function handleQuick(question) {
  inputText.value = question
  handleSend()
}

// 清空对话
function handleClear() {
  proxy.$modal.confirm('确定清空所有对话记录吗？').then(() => {
    clearHistory().then(() => {
      messages.value = []
      proxy.$modal.msgSuccess('已清空')
    }).catch(() => {
      // 即使接口失败也清空本地
      messages.value = []
    })
  }).catch(() => {})
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (msgContainer.value) {
      msgContainer.value.scrollTop = msgContainer.value.scrollHeight
    }
  })
}

// 滚动事件（加载更多历史）
function handleScroll() {
  // 预留：上拉加载历史消息
}

// 简易 Markdown → HTML 渲染
function formatContent(content) {
  if (!content) return ''
  // 转义HTML
  let html = content
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
  // 粗体 **text**
  html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  // 行内代码
  html = html.replace(/`([^`]+)`/g, '<code>$1</code>')
  // 换行
  html = html.replace(/\n\n/g, '</p><p>')
  html = html.replace(/\n/g, '<br>')
  // 无序列表 - item
  html = html.replace(/• (.+?)(?=<br>|$)/g, '<li>$1</li>')
  html = html.replace(/((?:<li>.*<\/li>)+)/g, '<ul>$1</ul>')
  // 包裹段落
  html = '<p>' + html + '</p>'
  // 清理空标签
  html = html.replace(/<p><\/p>/g, '')
  html = html.replace(/<ul><\/ul>/g, '')
  return html
}
</script>

<style lang="scss" scoped>
.ai-consult-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 84px);
  background: var(--el-bg-color-page, #f5f7fa);
  border-radius: 8px;
  overflow: hidden;
  margin: -8px;
}

// 顶部栏
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  flex-shrink: 0;

  .header-left {
    display: flex;
    align-items: center;
    gap: 10px;

    .ai-icon {
      font-size: 24px;
      color: #409EFF;
    }

    .header-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }

    .status-tag {
      font-size: 11px;
    }
  }
}

// 消息区域
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
}

// 欢迎区域
.welcome-section {
  text-align: center;
  padding: 60px 20px;

  .welcome-icon {
    font-size: 64px;
    color: #409EFF;
    margin-bottom: 16px;
  }

  h2 {
    font-size: 22px;
    color: #303133;
    margin: 0 0 8px;
  }

  .welcome-desc {
    color: #909399;
    margin-bottom: 24px;
  }

  .quick-questions {
    .quick-title {
      font-size: 13px;
      color: #909399;
      margin-bottom: 10px;
    }

    .quick-tag {
      margin: 5px 6px;
      cursor: pointer;
      border: 1px dashed #dcdfe6;
      background: #fff;
      color: #606266;
      padding: 6px 14px;
      border-radius: 16px;
      transition: all 0.2s;

      &:hover {
        color: #409EFF;
        border-color: #409EFF;
        background: #ecf5ff;
      }
    }
  }
}

// 消息行
.message-row {
  display: flex;
  margin-bottom: 20px;
  align-items: flex-start;

  &.message-user {
    flex-direction: row-reverse;

    .message-body {
      align-items: flex-end;
      margin-right: 12px;
      margin-left: 0;
    }

    .message-sender {
      text-align: right;
    }
  }
}

.message-avatar {
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  overflow: hidden;
  background: #e8f4ff;

  .avatar-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .ai-avatar-icon {
    width: 100%;
    height: 100%;
    color: #409EFF;
    padding: 4px;
  }
}

.message-body {
  display: flex;
  flex-direction: column;
  margin-left: 12px;
  max-width: 70%;
}

.message-sender {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.7;
  word-break: break-word;
}

.bubble-user {
  background: #409EFF;
  color: #fff;
  border-top-right-radius: 4px;
}

.bubble-ai {
  background: #fff;
  color: #303133;
  border-top-left-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.message-time {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 4px;
}

// Markdown内容样式
.message-text {
  :deep(p) { margin: 0 0 8px; }
  :deep(p:last-child) { margin-bottom: 0; }
  :deep(ul), :deep(ol) { padding-left: 18px; margin: 6px 0; }
  :deep(li) { margin-bottom: 3px; }
  :deep(strong) { font-weight: 600; }
  :deep(code) {
    background: rgba(0,0,0,0.06);
    padding: 2px 6px;
    border-radius: 3px;
    font-size: 13px;
  }
  :deep(pre) {
    background: #f0f2f5;
    padding: 12px;
    border-radius: 6px;
    overflow-x: auto;
  }
}

// 打字动画
.typing-dots {
  display: flex;
  gap: 5px;
  padding: 4px 0;

  span {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #909399;
    animation: typing 1.4s ease-in-out infinite both;

    &:nth-child(1) { animation-delay: 0s; }
    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes typing {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

// 底部输入区
.chat-input-area {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  padding: 16px 20px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  flex-shrink: 0;

  .chat-input {
    flex: 1;
  }

  .send-btn {
    height: 44px;
    padding: 0 20px;
    flex-shrink: 0;
  }
}

// 暗黑模式适配
:global(.dark) {
  .chat-header {
    background: var(--el-bg-color);
  }
  .chat-messages {
    background: var(--el-bg-color-page);
  }
  .chat-input-area {
    background: var(--el-bg-color);
  }
  .bubble-ai {
    background: var(--el-bg-color);
  }
}

// 响应式
@media (max-width: 768px) {
  .message-body {
    max-width: 85%;
  }
}
</style>
