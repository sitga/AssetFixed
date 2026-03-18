<template>
  <div class="login-page">
    <div class="login-background">
      <div class="login-shape login-shape-1"></div>
      <div class="login-shape login-shape-2"></div>
      <div class="login-shape login-shape-3"></div>
    </div>
    <div class="login-card">
      <div class="login-logo">
        <div class="logo-icon">
          <img :src="logoUrl" alt="公司标识" />
        </div>
      </div>
      <div class="login-title">固定资产管理系统</div>
      <div class="login-subtitle">企业内网资产台账与审批平台</div>

      <el-form :model="form" @submit.prevent class="login-form">
        <el-form-item>
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名" 
            size="large"
            :prefix-icon="User"
            @keyup.enter="submit" 
          />
        </el-form-item>
        <el-form-item>
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码" 
            size="large"
            :prefix-icon="Lock"
            show-password 
            @keyup.enter="submit" 
          />
        </el-form-item>
        <el-button class="login-submit" type="primary" size="large" @click="submit" :loading="loading">
          <span>登录系统</span>
          <el-icon class="login-arrow"><ArrowRight /></el-icon>
        </el-button>
      </el-form>

      <div class="login-footer">
        <div class="login-note">默认管理员账号：<code>admin</code> / <code>admin123</code></div>
      </div>
    </div>
    <div class="login-copyright">
      <span>© 2024 固定资产管理系统 · 企业内网平台</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ArrowRight, Lock, User } from "@element-plus/icons-vue";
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
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: linear-gradient(135deg, #1e3a5f 0%, #0d253f 50%, #1a365d 100%);
  position: relative;
  overflow: hidden;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.login-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
}

.login-shape-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  top: -200px;
  right: -100px;
  animation: float 20s ease-in-out infinite;
}

.login-shape-2 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #06b6d4 0%, #0891b2 100%);
  bottom: -100px;
  left: -100px;
  animation: float 15s ease-in-out infinite reverse;
}

.login-shape-3 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse 10s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
  }
  25% {
    transform: translate(20px, -20px) rotate(5deg);
  }
  50% {
    transform: translate(-10px, 20px) rotate(-5deg);
  }
  75% {
    transform: translate(-20px, -10px) rotate(3deg);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.1;
  }
  50% {
    transform: translate(-50%, -50%) scale(1.1);
    opacity: 0.15;
  }
}

.login-card {
  width: min(420px, 92vw);
  padding: 40px 36px 32px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  box-shadow: 
    0 25px 50px -12px rgba(0, 0, 0, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.1);
  position: relative;
  z-index: 10;
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-logo {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.logo-icon {
  width: 72px;
  height: 72px;
  border-radius: 18px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.4);
  padding: 12px;
}

.logo-icon img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  filter: brightness(0) invert(1);
}

.login-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a202c;
  text-align: center;
  letter-spacing: -0.02em;
  margin-bottom: 6px;
}

.login-subtitle {
  margin-bottom: 28px;
  font-size: 14px;
  color: #64748b;
  text-align: center;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.login-form :deep(.el-input__wrapper) {
  padding: 4px 12px;
  border-radius: 10px !important;
  box-shadow: 0 0 0 1px #e2e8f0 inset !important;
  transition: all 0.2s ease !important;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset !important;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset !important;
}

.login-form :deep(.el-input__inner) {
  font-size: 15px;
  padding: 8px 0;
}

.login-form :deep(.el-input__prefix) {
  color: #94a3b8;
}

.login-submit {
  width: 100%;
  height: 48px;
  margin-top: 12px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px !important;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-arrow {
  transition: transform 0.2s ease;
}

.login-submit:hover .login-arrow {
  transform: translateX(4px);
}

.login-footer {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #e2e8f0;
}

.login-note {
  font-size: 13px;
  color: #94a3b8;
  text-align: center;
}

.login-note code {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: "SF Mono", Monaco, "Cascadia Code", monospace;
  font-size: 12px;
  color: #64748b;
}

.login-copyright {
  position: absolute;
  bottom: 24px;
  left: 0;
  right: 0;
  text-align: center;
  z-index: 10;
}

.login-copyright span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

@media (max-width: 480px) {
  .login-card {
    padding: 32px 24px 28px;
  }
  
  .login-title {
    font-size: 22px;
  }
  
  .logo-icon {
    width: 60px;
    height: 60px;
  }
}
</style>
