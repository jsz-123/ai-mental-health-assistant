<template>
    <div>
        <PageHead title="咨询记录" />
        <el-table :data="tableData" style="width:100%">
            <el-table-column label="会话ID" width="200" fixed="left">
                <template #default="scope">
                    <el-avatar>
                        {{ scope.row.userNickname }}
                    </el-avatar>
                </template>
            </el-table-column>
            <el-table-column label="情绪日志">
                <template #default="scope">
                    <div class="session-title">{{ scope.row.sessionTitle }}</div>
                    <div class="session-preview">{{ scope.row.lastMessageContent }}</div>
                </template>
            </el-table-column>
            <el-table-column prop="messageCount" label="消息数" width="200" />
            <el-table-column prop="lastMessageTime" label="时间" width="200" />
            <el-table-column label="操作" width="100">
                <template #default="scope">
                    <el-button type="primary" text size="mini" @click="viewSessionDetail(scope.row)">详情</el-button>
                </template>
            </el-table-column>
        </el-table>
        <el-pagination style="margin-top:25px;" :page-size="pagination.size" layout="prev,pager,next"
            :total="pagination.total" @change="handleChange" />
    </div>
    <el-dialog v-model="showDetail" title="咨询会话" width="70%" :close-on-click-modal="false" >
        <div class="session-detail">
            <div class="detail-header">
                <div class="detail-row">
                    <div class="detail-label">用户：</div>
                    <div class="detail-value">{{ sessionDetail.userNickname }}</div>
                </div>
                <div class="detail-row">
                    <div class="detail-label">创建时间：</div>
                    <div class="detail-value">{{ sessionDetail.lastMessageTime }}</div>
                </div>
                <div class="detail-row">
                    <div class="detail-label">消息数：</div>
                    <div class="detail-value">{{ sessionDetail.messageCount }}</div>
                </div>
            </div>
            <div class="message-container">
                <div class="meaasges-header"><h4>对话记录</h4></div>
                <div class="message-list" v-loading="loadingMessages">
                    <div v-for="item in messageList" :key="item.id" class="message-item"
                        :class="item.senderType === 1 ? 'user-message' : 'ai-message'">
                        <div class="message-header">
                            <span class="sender">{{ item.senderType === 1 ? '用户' : 'AI助手' }}</span>
                            <span class="time">{{ item.createdAt }}</span>
                        </div>
                        <div class="message-content">{{ item.content }}</div>
                    </div>
                </div>
            </div>
        </div>
        <template #footer>
            <el-button @click="showDetail = false">关闭</el-button>
        </template>
    </el-dialog>
</template>
<script setup>
import PageHead from '@/components/pageHead.vue'
import { ref, onMounted, reactive } from 'vue'
import { getConsultationPage, getMessagePage } from '@/api/admin.js'


//列表数据
const tableData = ref([])
//分页参数
const pagination = reactive({
    currentPage: 1,
    size: 10,
    total: 0
})
//会话详情
const sessionDetail = ref({})
//会话内部的消息列表
const messageList = ref([])
//加载状态
const loadingMessages = ref(false)
//会话点击触发详情弹窗显示
const viewSessionDetail = (row) => {
    loadingMessages.value = true
    showDetail.value = true
    //获取会话内部的消息列表
    getMessagePage(row.id).then(res => {
        // console.log(res,'会话内部的消息列表')
        loadingMessages.value = false
        messageList.value = res
        sessionDetail.value = row
        
    })
}
//获取咨询咨询记录列表
onMounted(() => {
    handleSearch()
})
//分页
const handleChange = (page) => {

    pagination.currentPage = page
    handleSearch()
}
//封装分页查询方法
const handleSearch = () => {
    getConsultationPage(pagination).then(res => {
        const { records, total } = res
        console.log(records, '咨询咨询记录列表')
        tableData.value = records
        pagination.total = total
    })
}
//咨询记录详情弹窗开关控制变量
const showDetail = ref(false)
</script>
<style lang="scss" scoped>
.session-title {
    font-weight: 500;
    color: #333;
    margin-bottom: 4px;
}

.session-preview {
    font-size: 13px;
    color: #666;
    margin-bottom: 4px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}

.session-detail {
    max-height: 70vh;
    overflow-y: auto;

    .detail-header {
        margin-bottom: 20px;
        padding: 16px;
        background: #f8f9fa;
        border-radius: 8px;
        border: 1px solid #e9ecef;
    }

    .detail-row {
        display: flex;
        align-items: center;
        margin-bottom: 8px;

        :last-child {
            margin-bottom: 0;
        }

        .detail-label {
            font-weight: 500;
            color: #495057;
            min-width: 80px;
            margin-right: 8px;
        }

        .detail-value {
            color: #333;
        }
    }
}

.message-container {
    margin-top: 20px;

    .message-header {
        margin-bottom: 16px;

        h4 {
            margin: 0;
            color: #333;
            font-size: 16px;
            font-weight: 500;
        }
    }

    .message-list {
        max-height: 400px;
        overflow-y: auto;
        border: 1px solid #e9ecef;
        border-radius: 8px;
        padding: 16px;
        background: #fff;

        .message-item {
            margin-bottom: 12px;
            padding: 12px;
            border-radius: 8px;
            background: #f8f9fa;
            border: 1px solid #e9ecef;

            :last-child {
                margin-bottom: 0;
            }

            &.user-message {
                background: #e8f4fd;
            }

            &.ai-message {
                background: #f0f9f0;
            }
        }

        .message-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;

            .sender {
                font-weight: 500;
                color: #333;
                display: flex;
                align-items: center;
                gap: 4px;
            }

            .time {
                font-size: 12px;
                color: #999;
            }

            .message-content {
                color: #333;
                line-height: 1.6;
                white-space: pre-wrap;
                margin-top: 8px;
                font-size: 14px;
            }
        }
    }
}
</style>