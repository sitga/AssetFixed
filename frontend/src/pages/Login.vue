<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-title">固定资产管理系统</div>
      <el-form :model="form" @submit.prevent>
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" show-password />
        </el-form-item>
        <el-button style="width: 100%" @click="submit" :loading="loading">登录</el-button>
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
  display: grid;
  place-items: center;
  padding: 24px;
  background: #d9eaf8;
}

.login-card {
  width: min(390px, 92vw);
  border-radius: 18px;
  border: 1px solid #b7d2e8;
  background: rgba(247, 251, 255, 0.95);
  padding: 28px;
  box-shadow: 0 20px 44px rgba(16, 51, 77, 0.16);
}

.login-title {
  font-size: 24px;
  font-weight: 700;
  color: #10334d;
  margin-bottom: 18px;
}

.login-note {
  margin-top: 14px;
  font-size: 12px;
  color: #6c879c;
}
</style>
