import service from '@/utils/request'
//登录接口
export function login(data){
    return service.post('/user/login',data)
}
//获取分类树
export function categoryTree(){
    return service.get('/knowledge/category/tree')
}
//知识文章列表
export function articlePage(params){
    return service.get('/knowledge/article/page',{params})
}

//文件上传
export function uploadFile(file,businessInfo){
    const formData = new FormData()
    formData.append('file', file)
    formData.append('businessType', 'ARTICLE')
    formData.append('businessId', businessInfo.businessId)
    formData.append('businessField', 'cover')
    return service.post('/file/upload', formData,{
        headers:{
            'content-type':'multipart/form-data'
        }
    })
}

//创建文章
export function createArticle(data){
    return service.post('/knowledge/article',data)
}
//获取文章详情（编辑时使用）
export function getArticleDetail(id){
    return service.get(`/knowledge/article/${id}`)
}
//更新文章详情
export function updateArticle(id,data){
    return service.put(`/knowledge/article/${id}`,data)
}
//更新文章状态
export function updateArticleStatus(id,data){
    return service.put(`/knowledge/article/${id}/status`,data)
}
//删除文章
export function deleteArticle(id){
    return service.delete(`/knowledge/article/${id}`)
}
//咨询咨询记录列表
export function getConsultationPage(params){
    return service.get('/psychological-chat/sessions',{params})
}
//获取会话(弹窗内部）的消息列表
export function getMessagePage(sessionId){
    return service.get(`/psychological-chat/sessions/${sessionId}/messages`)
}
//获取情绪日志列表
export function getEmotionalPage(params){
    return service.get('/emotion-diary/admin/page',{params})
}
//删除情绪日志
export function deleteEmotional(id){
    return service.delete(`/emotion-diary/admin/${id}`)
}
//获取综合数据分析
export function getEmotionalAnalysis(){
    return service.get('/data-analytics/overview')
}
//退出登录
export function logout(){
    return service.post('/user/logout')
}