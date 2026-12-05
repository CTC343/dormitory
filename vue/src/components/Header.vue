<template>
  <div class="hdr">
    <div class="hdr-left">
      <button
        class="hdr-menu"
        type="button"
        aria-label="打开全部功能"
        :aria-expanded="menuOpen"
        @click="$emit('open-menu')"
      >
        <el-icon :size="22"><fold /></el-icon>
      </button>
      <span class="hdr-title">{{ pageTitle }}</span>
      <Clock class="hdr-clock" />
    </div>
    <div class="hdr-right">
      <el-dropdown
        trigger="click"
        @command="handleCommand"
      >
        <button
          type="button"
          class="hdr-user"
          aria-label="个人中心"
        >
          <div class="hdr-avatar">
            <el-icon :size="16"><user-filled /></el-icon>
          </div>
          <span class="hdr-name">个人中心</span>
          <el-icon class="hdr-arrow"><arrow-down /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="selfInfo">
              <el-icon :size="14"><user /></el-icon>
              <span style="margin-left: 6px">个人信息</span>
            </el-dropdown-item>
            <el-dropdown-item command="password">修改密码</el-dropdown-item>
            <el-dropdown-item
              command="logout"
              divided
            >
              <el-icon :size="14"><switch-button /></el-icon>
              <span style="margin-left: 6px">退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
    <ChangePasswordDialog ref="passwordDialog" />
  </div>
</template>

<script>
import request from '@/utils/request';
import Clock from '@/components/Clock';
import ChangePasswordDialog from '@/components/ChangePasswordDialog.vue';
import { ElMessage } from 'element-plus';

export default {
  name: 'Header',
  props: { pageTitle: String, menuOpen: Boolean },
  emits: ['open-menu'],
  components: { Clock, ChangePasswordDialog },
  methods: {
    handleCommand(cmd) {
      if (cmd === 'selfInfo') {
        this.$router.push('/selfInfo');
      } else if (cmd === 'password') {
        this.$refs.passwordDialog.open();
      } else if (cmd === 'logout') {
        sessionStorage.clear();
        request.get('/main/signOut');
        ElMessage({ message: '已退出登录', type: 'success' });
        this.$router.replace({ path: '/login' });
      }
    },
  },
};
</script>

<style scoped>
.hdr {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 100%;
}

.hdr-clock {
  font-size: 12px;
  color: var(--text-body);
  font-variant-numeric: tabular-nums;
  letter-spacing: 0;
  padding: 5px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.72);
  box-shadow: inset 0 0 0 1px rgba(35, 183, 164, 0.1);
}

.hdr-right {
  display: flex;
  align-items: center;
}

.hdr-user {
  border: 0;
  font: inherit;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 13px 6px 8px;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.2s var(--ease);
  background: rgba(255, 255, 255, 0.68);
  box-shadow: inset 0 0 0 1px rgba(35, 183, 164, 0.1);
}

.hdr-user:hover {
  background: var(--accent-light);
  box-shadow: 0 8px 18px rgba(35, 183, 164, 0.12);
}

.hdr-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--accent), var(--accent-blue));
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 18px rgba(35, 183, 164, 0.22);
}

.hdr-name {
  font-size: 12px;
  color: var(--text-body);
  font-weight: 500;
}

.hdr-arrow {
  color: var(--text-muted);
  font-size: 12px;
  transition: transform 0.2s;
}

.hdr-user:hover .hdr-arrow {
  color: var(--accent);
}
.hdr-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.hdr-menu,
.hdr-title {
  display: none;
}
@media (max-width: 768px) {
  .hdr-clock,
  .hdr-name,
  .hdr-arrow {
    display: none;
  }
  .hdr-menu {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: 42px;
    height: 42px;
    border: 1px solid var(--border);
    border-radius: 10px;
    background: white;
    color: var(--text-title);
    cursor: pointer;
  }
  .hdr-title {
    display: block;
    font-size: 16px;
    font-weight: 700;
    color: var(--text-title);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  .hdr-user {
    width: 42px;
    height: 42px;
    padding: 6px;
  }
}
</style>
