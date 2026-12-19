<template>
    <div>
        <PageHead title="知识文章">
            <template #buttons>
                <el-button type="primary" @click="handleEdit({})">新增</el-button>
            </template>
        </PageHead>
        <TableSearch :formItem = "formItem" @search="handleSearch"/>
        <el-table :data="tableData" style="width: 100%; margin-top: 25px">
            <el-table-column label="文章标题" width="200" fixed="left">
                <template #default="scope">
                    <div style="display:flex;align-items:center;">
                        <el-icon><Timer/></el-icon>
                        <span>{{ scope.row.title }}</span>
                    </div>
                </template>
            </el-table-column>
            <el-table-column label="文章类型" width="200">
                <template #default="scope">
                    <div style="display:flex;align-items:center;">
                        <el-icon><Timer/></el-icon>
                        <span>{{ categoryMap[scope.row.categoryId] }}</span>
                    </div>
                </template>
            </el-table-column>
            <el-table-column prop="authorName" label="作者" width="150"></el-table-column>
            <el-table-column prop="readCount" label="阅读量" width="150"></el-table-column>
            <el-table-column prop="updatedAt" label="发布时间" width="150"></el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
                <template #default="scope">
                    <el-button text type="primary" @click="handleEdit(scope.row)">编辑</el-button>
                    <el-button v-if="scope.row.status === 0 || scope.row.status === 2" text type="success" @click="handlePublish(scope.row)">发布</el-button>
                    <el-button v-if="scope.row.status === 1" text type="danger" @click="handleUnpublish(scope.row)">下架</el-button>
                    <el-button text type="danger" @click="handleDelete(scope.row)">删除</el-button> 
                </template>
            </el-table-column>
        </el-table>
        <el-pagination 
        style="margin-top:25px;"
        :page-size="pagination.size" 
        layout="prev,pager,next" 
        :total="pagination.total"
        @change="handleChange"
        />
        <ArticleDialog v-model:modelValue="dialogVisible" :article="currentArticle" :categories="categories" @success="handleSuccess"/>
    </div>  
</template> 
<script setup>
import PageHead from '@/components/pageHead.vue'
import TableSearch from '@/components/TableSearch.vue'
import { categoryTree,articlePage,getArticleDetail,updateArticleStatus,deleteArticle } from '@/api/admin'
import { onMounted,reactive,ref } from 'vue'
import { Timer } from '@element-plus/icons-vue'
import ArticleDialog from '@/components/ArticleDialog.vue'
import {ElMessageBox,ElMessage} from 'element-plus'
const formItem = [
    {comp:'input',prop:'title',label:'文章标题',placeholder:'请输入文章标题'},
    {comp:'select',prop:'category',label:'文章类型',placeholder:'请选择分类'},
    {comp:'input',prop:'status',label:'状态',placeholder:'请输入状态',options:[
        {label:'草稿',value:0},
        {label:'已发布',value:1},
        {label:'已下架',value:2}
    ]},
]
//分类映射
const categoryMap = reactive({})
//分类列表
const categories = ref([])
//列表数据
const tableData = ref([])
//新增和编辑弹窗开关控制变量
const dialogVisible = ref(false)
//子组件成功回调
const handleSuccess = () => {
    dialogVisible.value = false
    //刷新列表
    handleSearch()
}
//当前文章详情(用于接受编辑文章详情 ，并传递给ArticleDialog组件)
const currentArticle = ref(null)
//编辑
const handleEdit = (row) => {
    // console.log(row,'当前行数据')
    //新增文章
    if(!row.id){
        dialogVisible.value = true
        currentArticle.value = null
    }else{
        //编辑文章详情
        getArticleDetail(row.id).then(res => {
        console.log(res,'文章详情')
        currentArticle.value = res //将文章详情赋值给currentArticle，同时需要传递给ArticleDialog组件
        dialogVisible.value = true
    })
    }
}
//发布
const handlePublish = (row) => {
    ElMessageBox.confirm(`确认发布文章${row.title}吗？`,'确认',
        {
            confirmButtonText:'确定发布',
            cancelButtonText:'取消',
            type:'info'
        }
    ).then(() => {
        updateArticleStatus(row.id,{status:1}).then(res => {
            ElMessage.success('发布成功')
            handleSearch()
        })
    })
}
//下架
const handleUnpublish = (row) => {
    ElMessageBox.confirm(`确认下架文章${row.title}吗？`,'确认',
        {
            confirmButtonText:'确定下架',
            cancelButtonText:'取消',
            type:'info'
        }
    ).then(() => {
        updateArticleStatus(row.id,{status:2}).then(res => {
            ElMessage.success('下架成功')
            handleSearch()
        })
    })
}
//删除
const handleDelete = (row) => {
    ElMessageBox.confirm(`确认删除文章${row.title}吗？`,'确认',
        {
            confirmButtonText:'确定删除',
            cancelButtonText:'取消',
            type:'danger'
        }
    ).then(() => {
        deleteArticle(row.id).then(res => {
            ElMessage.success('删除成功')
            handleSearch()
        })
    })
}   
//分页参数
const pagination = reactive({
    currentPage:1,
    size:10,
    total:0
})
//分页改变
const handleChange = (val) => {
    pagination.currentPage = val
    handleSearch()
}
//封装的查询方法（包含分页，多处调用）
const handleSearch = async (formData) => {
    const params = {
        ...pagination,
        ...formData
    }
    const {records,total} = await articlePage(params)//获取分页数据
    pagination.total = total
    tableData.value = records
}

onMounted(async()=>{
    const data = await categoryTree()//获取分类树，分类数量和类型由后端决定，需要请求接口
    categories.value = data.map(item => {
        categoryMap[item.id] = item.categoryName
        return {
            label:item.categoryName,
            value:item.id
        }
    })
    console.log(categories.value)
    formItem[1].options = categories.value
    //获取列表
    handleSearch()
})


</script>
<style scoped>
.knowledge {
    padding: 20px;
}
</style>