<template>
  <div class="login-page">
    <div class="login-background">
      <div class="login-blob blob-1"></div>
      <div class="login-blob blob-2"></div>
      <div class="login-blob blob-3"></div>
    </div>

    <div class="login-container">
      <div class="login-card">
        <div class="login-brand">
          <div class="login-logo-wrapper">
            <img :src="logoUrl" alt="公司标识" class="login-logo" />
          </div>
          <h1 class="login-title">固定资产管理系统</h1>
          <p class="login-subtitle">企业内网资产台账与审批平台</p>
        </div>

        <el-form :model="form" class="login-form" @submit.prevent>
          <el-form-item class="login-form-item">
            <div class="input-label">用户名</div>
            <el-input
              v-model="form.username"
              size="large"
              placeholder="请输入用户名"
              class="login-input"
              @keyup.enter="submit"
            >
              <template #prefix>
                <el-icon class="input-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item class="login-form-item">
            <div class="input-label">密码</div>
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              placeholder="请输入密码"
              show-password
              class="login-input"
              @keyup.enter="submit"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-button
            class="login-submit"
            size="large"
            type="primary"
            :loading="loading"
            @click="submit"
          >
            <el-icon v-if="!loading"><ArrowRight /></el-icon>
            <span>登录系统</span>
          </el-button>
        </el-form>

        <div class="login-footer">
          <div class="login-divider">
            <span>默认账号</span>
          </div>
          <div class="login-hint">
            <el-tag size="small" effect="plain" type="info">admin / admin123</el-tag>
          </div>
        </div>
      </div>

      <div class="login-copyright">
        <p>© 2024 固定资产管理系统 · 企业内部使用</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { User, Lock, ArrowRight } from "@element-plus/icons-vue";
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
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
}

.login-background {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.login-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.6;
  animation: float 20s ease-in-out infinite;
}

.blob-1 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  top: -10%;
  left: -10%;
  animation-delay: 0s;
}

.blob-2 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  bottom: -10%;
  right: -10%;
  animation-delay: -5s;
}

.blob-3 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #d299c2 0%, #fef9d7 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -10s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(30px, -30px) scale(1.05);
  }
  50% {
    transform: translate(-20px, 20px) scale(0.95);
  }
  75% {
    transform: translate(20px, 30px) scale(1.02);
  }
}

.login-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 440px;
  padding: 24px;
}

.login-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 40px 36px 32px;
  box-shadow:
    0 25px 50px -12px rgba(0, 0, 0, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.5) inset;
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

.login-brand {
  text-align: center;
  margin-bottom: 32px;
}

.login-logo-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-radius: 20px;
  margin-bottom: 20px;
  box-shadow: 0 10px 30px rgba(37, 99, 235, 0.3);
}

.login-logo {
  width: 48px;
  height: 48px;
  object-fit: contain;
  filter: brightness(0) invert(1);
}

.login-title {
  font-size: 26px;
  font-weight: 800;
  color: #1e293b;
  margin: 0 0 8px;
  letter-spacing: -0.5px;
}

.login-subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0;
  font-weight: 500;
}

.login-form {
  margin-bottom: 24px;
}

.login-form-item {
  margin-bottom: 20px;
}

.login-form-item :deep(.el-form-item__content) {
  line-height: 1;
}

.input-label {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

.login-input :deep(.el-input__wrapper) {
  border-radius: 12px !important;
  padding: 4px 16px !important;
  box-shadow: 0 0 0 1px #e5e7eb inset !important;
  transition: all 0.2s ease;
}

.login-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #3b82f6 inset !important;
}

.login-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset, 0 0 0 4px rgba(59, 130, 246, 0.1) !important;
}

.login-input :deep(.el-input__inner) {
  height: 48px;
  font-size: 15px;
  font-weight: 500;
}

.input-icon {
  font-size: 18px;
  color: #9ca3af;
  margin-right: 8px;
}

.login-input :deep(.el-input__wrapper.is-focus) .input-icon {
  color: #3b82f6;
}

.login-submit {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px !important;
  margin-top: 8px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%) !important;
  border: none !important;
  box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4) !important;
  transition: all 0.3s ease !important;
}

.login-submit:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(37, 99, 235, 0.5) !important;
}

.login-submit:active {
  transform: translateY(0);
}

.login-footer {
  text-align: center;
}

.login-divider {
  position: relative;
  margin-bottom: 16px;
}

.login-divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, #e5e7eb, transparent);
}

.login-divider span {
  position: relative;
  display: inline-block;
  padding: 0 16px;
  font-size: 12px;
  color: #9ca3af;
  background: rgba(255, 255, 255, 0.95);
}

.login-hint :deep(.el-tag) {
  border-radius: 8px !important;
  padding: 6px 16px !important;
  height: auto !important;
  font-size: 13px;
  font-weight: 500;
}

.login-copyright {
  text-align: center;
  margin-top: 24px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
  font-weight: 500;
}

.login-copyright p {
  margin: 0;
}

@media (max-width: 480px) {
  .login-card {
    padding: 32px 24px 28px;
    border-radius: 20px;
  }

  .login-title {
    font-size: 22px;
  }

  .login-logo-wrapper {
    width: 64px;
    height: 64px;
    border-radius: 16px;
  }

  .login-logo {
    width: 36px;
    height: 36px;
  }
}
</style>
