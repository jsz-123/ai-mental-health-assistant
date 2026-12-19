import service from '@/utils/request'

export function register(data) {
    return service.post('/user/add',data)
}
//创建新回话（指的是用户第一次发送给AI消息的，并不是右上角的新建会话按钮）
export function startSession(data) {
    return service.post('/psychological-chat/session/start',data)
}
//分页查询会话历史
export function getSessionList(params) {
    return service.get('/psychological-chat/sessions',{params})
}

//删除会话
export function deleteSession(sessionId) {
    return service.delete(`/psychological-chat/sessions/${sessionId}`)
}
//获取选定的会话消息
export function getSelectedMessage(sessionId) {
    return service.get(`/psychological-chat/sessions/${sessionId}/messages`)
}
//获取情绪花园信息
export function getSessionEmotion(sessionId) {
    return service.get(`/psychological-chat/session/${sessionId}/emotion`)
}
//提交情绪日记
export function addEmotionDiary(data) {
    return service.post('/emotion-diary',data)
}
//获取推荐列表
export function getRecommendList(params) {
    return service.get('/knowledge/article/page',{params})
}
//获取文章详情
export function getArticleDetail(articleId) {
    return service.get(`/knowledge/article/${articleId}`)
}