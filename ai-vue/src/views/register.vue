<template>
    <div class="container">
        <div class="title">
            <div class="title-text">
                <h2>创建用户</h2>
                <p>请填写注册信息</p>
            </div>
        </div>
        <div class="form-container">
            <el-form :model="formData" :rules="rules" ref="submitFormRef" label-width="120px">
                <el-form-item label="用户名" prop="username" label-position="top">
                    <el-input v-model="formData.username" placeholder="请输入用户名" size="large" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email" label-position="top">
                    <el-input v-model="formData.email" placeholder="请输入邮箱" size="large" />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname" label-position="top">
                    <el-input v-model="formData.nickname" placeholder="请输入昵称(可选)" size="large" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone" label-position="top">
                    <el-input v-model="formData.phone" placeholder="请输入手机号(可选)" size="large" />
                </el-form-item>
                <el-form-item label="密码" prop="password" label-position="top">
                    <el-input v-model="formData.password" placeholder="请输入密码" type="password" size="large"
                        show-password="true" />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword" label-position="top">
                    <el-input v-model="formData.confirmPassword" placeholder="请输入确认密码" type="password" size="large"
                        show-password="true" />
                </el-form-item>
                <el-form-item label-position="top">
                    <el-button class="btn" type="primary" size="large"
                        @click="submitForm(submitFormRef)">创建用户</el-button>
                </el-form-item>
            </el-form>
        </div>
    </div>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { register } from '@/api/frontend'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
const router = useRouter()
const formData = reactive({
    "username": '',
    "email": '',
    "nickname": '',
    "phone": '',
    "password": '',
    "confirmPassword": '',
    "gender": 0,
    "userType": 1
})

const rules = reactive({
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
    confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }]
})
const submitFormRef = ref(null)
const submitForm = async (formEl) => {
    if (!formEl) {
        ElMessage.error('表单元素不存在')
        return
    }
    formEl.validate(async (valid) => {
        register(formData).then(({ data }) => {
            if (!data) {
                ElMessage.success('注册成功')
                //跳转登录页
                router.push('/auth/login')
            }
            if (data.code === 'BUSINESS_ERROR') {
                ElMessage.error(data.msg)
                return
            }
        })
    })
}
</script>
<style lang="scss" scoped>
.container {
    width: 384px;

    .flex-box {
        display: flex;
        align-items: center;
    }

    .title {
        .title-text {
            text-align: center;

            h2 {
                font-size: 36px;
                margin-bottom: 10px;
            }

            p {
                font-size: 18px;
                color: #6b7280;
            }
        }
    }

    .form-container {
        margin-top: 30px;

        .btn {
            margin-top: 40px;
            width: 100%;
        }

        .footer {
            padding: 30px;
            text-align: center;
        }
    }
}
</style>