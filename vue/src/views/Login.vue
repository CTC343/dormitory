<template>
  <div class="login-wrap">
    <!-- decorative left panel -->
    <div class="login-art">
      <div class="art-pattern"></div>
      <div class="art-content">
        <div class="art-icon">
          <svg
            width="40"
            height="40"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.5"
            stroke-linecap="round"
            stroke-linejoin="round"
          >
            <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
            <polyline points="9 22 9 12 15 12 15 22" />
          </svg>
        </div>
        <h1>渭南师范学院</h1>
        <p>高效管理 · 贴心服务</p>
      </div>
      <div class="art-footer"> WNU </div>
    </div>

    <!-- right form panel -->
    <div class="login-form-side">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>请登录您的账号以继续</p>
        </div>

        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="large"
          class="form-fields"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              clearable
              @input="loginError = ''"
            >
              <template #prefix>
                <el-icon><user /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              placeholder="密码"
              show-password
              @input="loginError = ''"
            >
              <template #prefix>
                <el-icon><lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="identity">
            <div class="role-select">
              <button
                type="button"
                :aria-pressed="form.identity === 'stu'"
                class="role-chip"
                :class="{ active: form.identity === 'stu' }"
                @click="selectRole('stu')"
              >
                <el-icon :size="16"><user /></el-icon>
                学生
              </button>
              <button
                type="button"
                :aria-pressed="form.identity === 'dormManager'"
                class="role-chip"
                :class="{ active: form.identity === 'dormManager' }"
                @click="selectRole('dormManager')"
              >
                <el-icon :size="16"><avatar /></el-icon>
                宿管
              </button>
              <button
                type="button"
                :aria-pressed="form.identity === 'admin'"
                class="role-chip"
                :class="{ active: form.identity === 'admin' }"
                @click="selectRole('admin')"
              >
                <el-icon :size="16"><setting /></el-icon>
                管理员
              </button>
              <button
                type="button"
                class="role-chip"
                :aria-pressed="form.identity === 'worker'"
                :class="{ active: form.identity === 'worker' }"
                @click="selectRole('worker')"
              >
                <el-icon :size="16"><tools /></el-icon>维修工
              </button>
            </div>
          </el-form-item>

          <p
            v-if="loginError"
            class="login-error"
            role="alert"
          >
            <el-icon><circle-close-filled /></el-icon>
            <span>{{ loginError }}</span>
          </p>

          <el-form-item>
            <el-button
              :disabled="!disabled"
              :loading="submitting"
              type="primary"
              class="login-btn"
              @click="login"
              >登 录</el-button
            >
          </el-form-item>
        </el-form>
        <el-button
          text
          @click="$refs.registerDialog.open()"
          >还没有账号？学生注册</el-button
        >
        <StudentRegisterDialog
          ref="registerDialog"
          @registered="
            (username) => {
              form.username = username;
              form.password = '';
              form.identity = 'stu';
            }
          "
        />
      </div>
    </div>
  </div>
</template>

<script src="@/assets/js/Login.js"></script>

<style scoped>
.login-wrap {
  position: fixed;
  inset: 0;
  display: flex;
}

/* —— left decorative panel —— */
.login-art {
  width: 44%;
  background: var(--sidebar-bg);
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.art-pattern {
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 20% 80%, rgba(196, 93, 62, 0.12) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(232, 168, 138, 0.08) 0%, transparent 50%);
}

.art-pattern::after {
  content: '';
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='.75' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='.04'/%3E%3C/svg%3E");
  pointer-events: none;
}

.art-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 40px;
}

.art-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: linear-gradient(135deg, var(--accent), #d4896e);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 32px;
  box-shadow: 0 8px 24px rgba(196, 93, 62, 0.35);
}

.art-content h1 {
  font-family: var(--font-display);
  font-size: 38px;
  font-weight: 900;
  color: rgba(255, 255, 255, 0.92);
  line-height: 1.3;
  margin-bottom: 16px;
  letter-spacing: 2px;
  white-space: nowrap;
}

.art-content p {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.4);
  letter-spacing: 4px;
}

.art-footer {
  position: absolute;
  bottom: 24px;
  color: rgba(255, 255, 255, 0.2);
  font-size: 11px;
  letter-spacing: 1px;
}

/* —— right form panel —— */
.login-form-side {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-page);
  padding: 40px;
}

.login-card {
  width: 100%;
  max-width: 400px;
}

.login-header {
  margin-bottom: 36px;
}

.login-header h2 {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 700;
  color: var(--text-title);
  margin-bottom: 8px;
}

.login-header p {
  color: var(--text-muted);
  font-size: 14px;
}

/* inputs */
.form-fields .el-input :deep(.el-input__wrapper) {
  padding: 10px 16px;
  border-radius: var(--r-md);
  background: var(--bg-card);
  box-shadow: var(--shadow-xs), 0 0 0 1px var(--border) inset;
}

.form-fields .el-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: var(--shadow-sm), 0 0 0 2px var(--accent) inset;
}

.form-fields .el-input :deep(.el-input__inner) {
  font-size: 14px;
}

.form-fields .el-input :deep(.el-input__prefix) {
  align-items: center;
}

.form-fields .el-input :deep(.el-input__prefix .el-icon) {
  display: flex;
  align-items: center;
  justify-content: center;
}

/* role selector */
.role-select {
  display: flex;
  gap: 10px;
  width: 100%;
}

.role-chip {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 0;
  border: 1.5px solid var(--border);
  border-radius: var(--r-md);
  cursor: pointer;
  font-size: 13px;
  font-family: inherit;
  font-weight: 500;
  color: var(--text-muted);
  background: var(--bg-card);
  transition: all 0.2s var(--ease);
}

.role-chip:hover {
  border-color: var(--accent);
  color: var(--accent);
}

.role-chip.active {
  background: var(--accent);
  border-color: var(--accent);
  color: #fff;
  box-shadow: 0 4px 12px rgba(196, 93, 62, 0.3);
}

/* login button */
.login-btn {
  width: 100%;
  height: 48px;
  border-radius: var(--r-md) !important;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 3px;
}

.login-error {
  display: flex;
  align-items: center;
  gap: 7px;
  min-height: 22px;
  margin: -8px 2px 14px;
  color: var(--el-color-danger);
  font-size: 13px;
}

@media (max-width: 768px) {
  .login-wrap {
    display: block;
    overflow-y: auto;
    overscroll-behavior: contain;
    background: url('~@/assets/images/campus-bg-mobile.jpg') center / cover no-repeat;
    padding-bottom: env(safe-area-inset-bottom);
  }

  .login-art {
    width: 100%;
    padding-top: env(safe-area-inset-top);
    background: transparent;
  }

  .art-content {
    display: grid;
    grid-template-columns: 46px minmax(0, 1fr);
    gap: 4px 14px;
    width: 100%;
    max-width: 440px;
    padding: 28px 24px;
    text-align: left;
  }

  .art-icon {
    grid-row: 1 / 3;
    width: 46px;
    height: 46px;
    margin: 0;
    border-radius: 12px;
  }

  .art-icon svg {
    width: 28px;
    height: 28px;
  }
  .art-content h1 {
    font-size: 20px;
    letter-spacing: 0;
    margin: 0;
    color: var(--text-title);
  }
  .art-footer {
    display: none;
  }
  .art-content p {
    font-size: 12px;
    letter-spacing: 1px;
    color: var(--text-body);
  }

  .login-form-side {
    display: block;
    max-width: 440px;
    margin: 0 auto;
    padding: 24px 16px;
    background: transparent;
  }

  .login-card {
    max-width: none;
    padding: 24px 20px;
    background: rgba(255, 255, 255, 0.84);
    border: 1px solid var(--border-light);
    border-radius: 18px;
    box-shadow: var(--shadow-sm);
  }

  .login-header {
    margin-bottom: 24px;
  }
  .login-header h2 {
    font-size: 24px;
  }
  .role-select {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }
  .role-chip {
    min-height: 44px;
  }
  .role-chip:focus-visible {
    outline: 2px solid var(--accent-blue);
    outline-offset: 3px;
  }
  .login-card > .el-button {
    width: 100%;
    min-height: 44px;
    margin: 0;
  }
  .form-fields .el-input :deep(.el-input__inner) {
    font-size: 16px;
  }
}
</style>
