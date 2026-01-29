import { defineStore } from "pinia";
import { orgApi, type Department, type Role, type UserAccount } from "../api/org";

export const useOrgStore = defineStore("org", {
  state: () => ({
    departments: [] as Department[],
    roles: [] as Role[],
    users: [] as UserAccount[],
    loaded: {
      departments: false,
      roles: false,
      users: false
    }
  }),
  actions: {
    async loadDepartments(force = false) {
      if (this.loaded.departments && !force) return;
      const resp = await orgApi.listDepartments({ page: 0, size: 500 });
      if (resp.success) {
        this.departments = resp.data.items;
        this.loaded.departments = true;
      }
    },
    async loadRoles(force = false) {
      if (this.loaded.roles && !force) return;
      const resp = await orgApi.listRoles({ page: 0, size: 500 });
      if (resp.success) {
        this.roles = resp.data.items;
        this.loaded.roles = true;
      }
    },
    async loadUsers(force = false) {
      if (this.loaded.users && !force) return;
      const resp = await orgApi.listUsers({ page: 0, size: 500 });
      if (resp.success) {
        this.users = resp.data.items;
        this.loaded.users = true;
      }
    },
    async refreshDepartments() {
      await this.loadDepartments(true);
    },
    async refreshRoles() {
      await this.loadRoles(true);
    },
    async refreshUsers() {
      await this.loadUsers(true);
    },
    clear() {
      this.departments = [];
      this.roles = [];
      this.users = [];
      this.loaded = { departments: false, roles: false, users: false };
    }
  }
});
