<template>
    <div class="backend-layout">
        <el-container class="container">
            <Sidebar />
            <el-container>
                <el-header>
                    <Navbar />
                </el-header>
                <el-main class="main-container">
                    <router-view class="content-container"/>
                </el-main> 
            </el-container>
        </el-container>
    </div>
</template>
<script setup>
import Sidebar from './Sidebar.vue'
import Navbar from './Navbar.vue'
</script>
<style lang="scss" scoped>
.backend-layout {
    .el-header{
        height: 74px !important;
    }
    height: 100vh;
    .container {
        height: 100%;
        .content-container {
            padding: 20px;
            background-color: #ffffff;
            min-height: calc(100% - 74px);
        }
    }
}
</style>