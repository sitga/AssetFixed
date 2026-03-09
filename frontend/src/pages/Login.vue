<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-logo">
        <img :src="logoUrl" alt="公司标识" />
      </div>
      <div class="login-title">固定资产管理系统</div>
      <div class="login-subtitle">企业内网资产台账与审批平台</div>

      <el-form :model="form" @submit.prevent>
        <el-form-item>
          <el-input v-model="form.username" placeholder="请输入用户名" @keyup.enter="submit" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password @keyup.enter="submit" />
        </el-form-item>
        <el-button class="login-submit" @click="submit" :loading="loading">
          <el-icon><Key /></el-icon>
          <span>登录系统</span>
        </el-button>
      </el-form>

      <div class="login-note">默认管理员账号：admin / admin123</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { Key } from "@element-plus/icons-vue";
import { authApi } from "../api/auth";
import { useAuthStore } from "../store/auth";
import logoUrl from "../assets/company-logo.svg";

const router = useRouter();
const auth = useAuthStore();
const loading = ref(false);
const form = reactive({
  username: "",
  password: ""
});

const submit = async () => {
  if (!form.username || !form.password) return;
  loading.value = true;
  try {
    const response = await authApi.login(form.username, form.password);
    if (response.success) {
      auth.setToken(response.data.token);
      router.push("/dashboard");
    }
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background: #bcc5cf;
}

.login-card {
  width: min(390px, 92vw);
  padding: 28px 28px 24px;
  border: 1px solid #aebbc8;
  border-radius: 8px;
  background: rgba(248, 251, 253, 0.96);
}

.login-logo {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}

.login-logo img {
  width: 56px;
  height: 56px;
  object-fit: contain;
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e3346;
  text-align: center;
}

.login-subtitle {
  margin: 6px 0 20px;
  font-size: 12px;
  color: #6a7f90;
  text-align: center;
}

.login-submit {
  width: 100%;
}

.login-note {
  margin-top: 14px;
  font-size: 12px;
  color: #748899;
  text-align: center;
}
</style>
