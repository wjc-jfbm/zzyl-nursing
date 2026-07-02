import request from '@/utils/request'

// 发送消息，获取AI回复（流式）
export function sendMessage(data) {
  return request({
    url: '/aiconsult/chat',
    method: 'post',
    data: data,
    timeout: 60000  // AI回复较慢，设置60秒超时
  })
}

// 获取对话历史
export function getHistory() {
  return request({
    url: '/aiconsult/history',
    method: 'get'
  })
}

// 清空对话历史
export function clearHistory() {
  return request({
    url: '/aiconsult/history',
    method: 'delete'
  })
}
