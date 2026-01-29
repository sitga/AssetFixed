<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-title">固定资产管理系统</div>
      <div class="login-sub">企业内网安全访问</div>
      <el-form :model="form" @submit.prevent>
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" show-password />
        </el-form-item>
        <el-button type="primary" style="width: 100%" @click="submit" :loading="loading">
          登录
        </el-button>
      </el-form>
      <div class="login-note">默认管理员账号：admin / admin123</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { authApi } from "../api/auth";
import { useAuthStore } from "../store/auth";
import { useRouter } from "vue-router";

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
  background: radial-gradient(circle at top, #edf2f7, #f9f4e6 55%, #f6f0dd 100%);
}

.login-card {
  width: min(360px, 90vw);
  background: #ffffff;
  border-radius: 18px;
  padding: 32px;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.15);
}

.login-title {
  font-size: 20px;
  font-weight: 700;
}

.login-sub {
  margin: 6px 0 18px;
  color: #64748b;
}

.login-note {
  margin-top: 16px;
  font-size: 12px;
  color: #94a3b8;
}
</style>
