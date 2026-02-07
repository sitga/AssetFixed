import { defineStore } from "pinia";

type JwtPayload = {
  sub?: string;
  uid?: number;
  dept?: number;
  perms?: string[];
  exp?: number;
};

const parseJwt = (token: string): JwtPayload => {
  if (!token) return {};
  const parts = token.split(".");
  if (parts.length < 2) return {};
  try {
    const base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
    const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), "=");
    const json = atob(padded);
    return JSON.parse(decodeURIComponent(escape(json)));
  } catch {
    try {
      const base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), "=");
      return JSON.parse(atob(padded));
    } catch {
      return {};
    }
  }
};

const initToken = localStorage.getItem("asset_token") || "";
const initPayload = parseJwt(initToken);

export const useAuthStore = defineStore("auth", {
  state: () => ({
    token: initToken,
    username: initPayload.sub || "",
    userId: initPayload.uid || 0,
    departmentId: initPayload.dept || 0,
    permissions: initPayload.perms || []
  }),
  actions: {
    setToken(token: string) {
      this.token = token;
      localStorage.setItem("asset_token", token);
      const payload = parseJwt(token);
      this.username = payload.sub || "";
      this.userId = payload.uid || 0;
      this.departmentId = payload.dept || 0;
      this.permissions = payload.perms || [];
    },
    clear() {
      this.token = "";
      this.username = "";
      this.userId = 0;
      this.departmentId = 0;
      this.permissions = [];
      localStorage.removeItem("asset_token");
    },
    isTokenExpired() {
      if (!this.token) return true;
      const payload = parseJwt(this.token);
      if (!payload.exp) return false;
      return Date.now() / 1000 >= payload.exp;
    },
    hasPermission(code: string) {
      return this.permissions.includes("admin:all") || this.permissions.includes(code);
    },
    hasAny(codes: string[]) {
      if (this.permissions.includes("admin:all")) return true;
      return codes.some((code) => this.permissions.includes(code));
    }
  }
});
