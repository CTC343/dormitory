<template>
  <el-container
    class="shell"
    :class="{ 'is-mobile': isMobile }"
  >
    <el-aside
      v-if="!isMobile"
      width="184px"
      class="shell-aside"
    >
      <Aside />
    </el-aside>
    <el-container class="shell-body">
      <el-header class="shell-header">
        <Header
          :page-title="pageTitle"
          :menu-open="menuOpen"
          @open-menu="menuOpen = true"
        />
      </el-header>
      <el-main
        ref="main"
        class="shell-main"
        aria-label="页面内容"
      >
        <router-view />
      </el-main>
    </el-container>
    <el-drawer
      v-if="isMobile"
      v-model="menuOpen"
      title="全部功能"
      direction="ltr"
      size="min(300px, 86vw)"
      class="mobile-menu-drawer"
    >
      <Aside @navigate="menuOpen = false" />
    </el-drawer>
    <nav
      v-if="isMobile"
      class="mobile-nav"
      :class="{ 'has-assistant': identity !== 'worker' }"
      aria-label="常用导航"
    >
      <router-link
        v-for="item in quickLinks"
        :key="item.path"
        :to="item.path"
        :aria-current="$route.path === item.path ? 'page' : undefined"
      >
        <el-icon :size="21"><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
      </router-link>
    </nav>
    <AssistantWidget v-if="identity !== 'worker'" />
  </el-container>
</template>

<script>
import Header from '@/components/Header';
import Aside from '@/components/Aside';
import AssistantWidget from '@/components/AssistantWidget';

export default {
  name: 'layout',
  components: { Header, Aside, AssistantWidget },
  data: () => ({
    identity: JSON.parse(sessionStorage.getItem('identity') || 'null'),
    isMobile: window.matchMedia('(max-width: 768px)').matches,
    menuOpen: false,
  }),
  computed: {
    pageTitle() {
      const titles = {
        home: '工作台',
        stuInfo: '学生信息',
        dormManagerInfo: '宿管信息',
        workerInfo: '维修工信息',
        buildingInfo: '楼宇信息',
        roomInfo: '房间信息',
        utilityInfo: '水电管理',
        accessInfo: '出入管理',
        noticeInfo: '公告信息',
        forumManageInfo: '帖子管理',
        repairInfo: '报修信息',
        adjustRoomInfo: '调宿申请',
        visitorInfo: '访客管理',
        myRoomInfo: '我的宿舍',
        forumInfo: '校园社区',
        applyChangeRoom: '申请调宿',
        applyRepairInfo: '报修申请',
        selfInfo: '个人信息',
        workerWorkbench: '维修工作台',
      };
      return titles[this.$route.path.slice(1)] || '宿舍管理';
    },
    quickLinks() {
      const account = { path: '/selfInfo', label: '我的', icon: 'User' };
      if (this.identity === 'stu')
        return [
          { path: '/myRoomInfo', label: '宿舍', icon: 'School' },
          { path: '/forumInfo', label: '社区', icon: 'ChatLineRound' },
          { path: '/applyRepairInfo', label: '报修', icon: 'Tools' },
          account,
        ];
      if (this.identity === 'worker')
        return [{ path: '/workerWorkbench', label: '维修工作台', icon: 'Tools' }, account];
      return [
        { path: '/home', label: '工作台', icon: 'HomeFilled' },
        { path: '/repairInfo', label: '报修', icon: 'Tools' },
        { path: '/accessInfo', label: '出入', icon: 'Connection' },
        account,
      ];
    },
  },
  watch: {
    '$route.path'() {
      this.menuOpen = false;
      this.$nextTick(() => {
        if (this.$refs.main) this.$refs.main.$el.scrollTop = 0;
      });
    },
  },
  mounted() {
    this.mobileQuery = window.matchMedia('(max-width: 768px)');
    this.mobileQuery.addEventListener('change', this.updateViewport);
  },
  beforeUnmount() {
    this.mobileQuery.removeEventListener('change', this.updateViewport);
  },
  methods: {
    updateViewport(event) {
      this.isMobile = event.matches;
      this.menuOpen = false;
    },
  },
};
</script>

<style scoped>
.shell {
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
}

.shell-aside {
  background: linear-gradient(180deg, rgba(233, 251, 255, 0.86), rgba(214, 245, 239, 0.82)),
    url('~@/assets/images/campus-bg.jpg') left center / cover no-repeat;
  position: relative;
  overflow: hidden;
}

/* noise grain overlay on sidebar */
.shell-aside::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.16), rgba(255, 255, 255, 0));
  pointer-events: none;
  z-index: 1;
}

.shell-body {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
}

.shell-header {
  height: 54px !important;
  background: linear-gradient(180deg, rgba(224, 249, 255, 0.92), rgba(255, 255, 255, 0.88)),
    url('~@/assets/images/campus-bg.jpg') top right / cover no-repeat;
  backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(215, 236, 234, 0.72);
  display: flex;
  align-items: center;
  padding: 0 26px;
  z-index: 10;
  flex-shrink: 0;
  box-shadow: 0 10px 28px rgba(20, 83, 92, 0.05);
}

.shell-main {
  padding: 0;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.24), rgba(255, 255, 255, 0.18)),
    url('~@/assets/images/campus-bg.jpg') center / cover no-repeat;
  overflow-y: auto;
  flex: 1;
  min-width: 0;
  min-height: 0;
  overscroll-behavior-y: contain;
}

.mobile-nav {
  position: fixed;
  inset: auto 0 0;
  z-index: 100;
  display: flex;
  padding: 6px 12px calc(6px + env(safe-area-inset-bottom));
  border-top: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.97);
  box-shadow: 0 -4px 20px rgba(20, 83, 92, 0.06);
}
.mobile-nav a {
  flex: 1;
  min-width: 0;
  min-height: 52px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  color: var(--text-muted);
  text-decoration: none;
  font-size: 11px;
  border-radius: 10px;
}
.mobile-nav.has-assistant {
  padding-right: 80px;
}
.mobile-nav a.router-link-active {
  color: #087a6b;
  background: var(--accent-light);
  font-weight: 700;
}
.mobile-nav a:focus-visible {
  outline: 2px solid var(--accent);
  outline-offset: -2px;
}
@media (max-width: 768px) {
  .shell {
    background: url('~@/assets/images/campus-bg-mobile.jpg') center / cover no-repeat;
  }
  .shell-header {
    height: calc(56px + env(safe-area-inset-top)) !important;
    padding: env(safe-area-inset-top) 12px 0;
    background: rgba(247, 253, 252, 0.85);
  }
  .shell-body {
    padding-bottom: calc(65px + env(safe-area-inset-bottom));
  }
  .shell-main {
    padding-bottom: 76px;
    background: transparent;
  }
}
</style>
