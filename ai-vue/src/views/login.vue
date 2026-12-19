<template>
    <div class="container">
        <div class="title">
            <div class="back-home">
                <el-icon><Back /></el-icon>
                <span>返回首页</span>
            </div>
            <div class="title-text">
                <h2>登录您的账户</h2>
                <p>登录您的登录信息以继续使用</p>
            </div>
        </div>
        <div class="form-container">
            <el-form
            ref="ruleFormRef"
            :model="formData"
            :rules="rules"
            label-position="top"
            >
            <el-form-item label="用户名和邮箱" prop="username">
                <el-input v-model="formData.username" placeholder="请输入用户名或邮箱"/>
            </el-form-item>
            <el-form-item label="密码",prop="password">
                <el-input v-model="formData.password" placeholder="请输入密码" type="password" show-password/>
            </el-form-item>
            <el-button class="btn" type="primary" size="large" @click="submitForm(ruleFormRef)">登录账户</el-button>
            </el-form>
            <div class="footer">
                <p>还没有账户？<router-link to="/auth/register">去注册</router-link></p>
            </div>
        </div>
    </div>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { login } from '@/api/admin'
import {useRouter} from 'vue-router'
const router = useRouter()
// 表单数据
const formData = reactive({
    username: '',
    password: ''
})
// 表单验证规则
const rules = reactive({
    username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
    ],
    password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
    ]
})
const ruleFormRef = ref()//获取表单实例
//登录
const submitForm = async (formEl) => {
    if(!formEl) return 
    await formEl.validate((valid,fields) => {
        if(valid){
            console.log('formData',formData)
            login(formData).then(data=>{
                //拿到结果，判断token是否存在
                if(!data.token){
                    return console.log('登录失败')
                }
                //登录成功 保存token和用户信息
                localStorage.setItem('token',data.token)
                localStorage.setItem('userInfo',JSON.stringify(data.userInfo))
                //根据用户角色决定跳转的页面
                if(data.userInfo.userType === 2){
                    router.push('/back/dashboard')
                }else{
                    router.push('/')
                }
            })
        }
    })
}
</script>
<style lang="scss" scoped>
.container {
    width:384px;
    .title{
        .back-home{
            margin-bottom: 60px;
        }
        .title-text{
            text-align: center;
            h2{
                font-size:36px;
                margin-bottom: 10px;
            }
            p{
                font-size:18px;
                color:#646464;
            }
        }
    }
    .form-container{
        margin-top:20px;
        .btn{
            margin-top: 20px;
            width: 100%;
        }
        .footer{
            padding:30px;
            text-align: center;
        }
    }
}
</style>