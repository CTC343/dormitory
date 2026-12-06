<template>
  <div class="workbench">
    <div class="page-heading"
      ><div
        ><p class="eyebrow">维修工作台</p><h2>楼宇维修概览</h2
        ><p>共 {{ buildings.length }} 栋楼 · {{ pendingTotal }} 单待办理</p></div
      ><el-button
        :loading="refreshing"
        @click="refresh"
        >刷新</el-button
      ></div
    >
    <p class="legend"
      >有未办理工单的楼宇会呼吸高亮，工单越多，亮度越高、节奏越快。点击楼宇查看工单。</p
    >
    <el-empty
      v-if="!buildings.length && !refreshing"
      description="暂无楼宇信息"
    />
    <div
      class="building-grid"
      v-loading="refreshing"
    >
      <button
        v-for="building in buildings"
        :key="building.dormBuildId"
        type="button"
        class="building-card"
        :class="{
          'has-pending': building.pending > 0,
          selected: selectedBuild === building.dormBuildId,
        }"
        :style="pulseStyle(building.pending)"
        @click="selectBuilding(building.dormBuildId)"
      >
        <span class="building-icon"
          ><el-icon><office-building /></el-icon
        ></span>
        <strong>{{ building.name || building.dormBuildId + '号楼' }}</strong>
        <span class="pending-count">{{ building.pending }} <small>单待办理</small></span>
        <span class="building-total"
          >共 {{ building.total }} 单 · {{ building.pending ? '等待维修' : '暂无待办' }}</span
        >
      </button>
    </div>
    <el-card
      v-if="selectedBuild !== null"
      class="orders-card"
    >
      <div class="orders-heading"
        ><h3>{{ selectedName }}的报修单</h3
        ><el-radio-group
          v-model="status"
          @change="
            pageNum = 1;
            loadOrders();
          "
          ><el-radio-button label="pending">未办理</el-radio-button
          ><el-radio-button label="completed">已受理</el-radio-button
          ><el-radio-button label="all">全部</el-radio-button></el-radio-group
        ></div
      >
      <el-table
        :data="orders"
        v-loading="ordersLoading"
        empty-text="当前筛选下暂无报修单"
      >
        <el-table-column
          prop="dormRoomId"
          label="房间"
          width="100"
        /><el-table-column
          prop="title"
          label="问题"
          min-width="170"
        />
        <el-table-column
          prop="orderBuildTime"
          label="提交时间"
          min-width="165"
        />
        <el-table-column
          label="状态"
          width="110"
          ><template #default="{ row }"
            ><el-tag :type="isComplete(row) ? 'success' : 'warning'">{{
              isComplete(row) ? '已受理' : '未办理'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column
          label="操作"
          width="120"
          ><template #default="{ row }"
            ><el-button
              size="small"
              type="primary"
              @click="openOrder(row)"
              >{{ isComplete(row) ? '查看详情' : '查看 / 办理' }}</el-button
            ></template
          ></el-table-column
        >
      </el-table>
      <el-pagination
        :pager-count="5"
        v-model:current-page="pageNum"
        :page-size="10"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadOrders"
      />
    </el-card>
    <el-dialog
      append-to-body
      v-model="dialog"
      :title="isComplete(current) ? '已受理工单' : '办理报修单'"
      width="min(700px, 94vw)"
      :close-on-click-modal="!submitting && !photoBusy"
      :close-on-press-escape="!submitting && !photoBusy"
      :show-close="!submitting && !photoBusy"
      @closed="clearOrder"
    >
      <h3>{{ current.title }}</h3
      ><p
        >{{ current.dormBuildId }} 号楼 · {{ current.dormRoomId }} 室 ·
        {{ current.orderBuildTime }}</p
      >
      <p class="description">{{ current.content }}</p>
      <div class="photo-pair"
        ><section
          ><h4>报修现场</h4
          ><el-image
            v-if="current.beforePhoto"
            :src="photoUrl(current.beforePhoto)"
            :preview-src-list="[photoUrl(current.beforePhoto)]"
            fit="cover" /><el-empty
            v-else
            :image-size="50"
            description="历史工单未附照片"
        /></section>
        <section
          ><h4>维修后照片</h4
          ><el-image
            v-if="isComplete(current) && current.afterPhoto"
            :src="photoUrl(current.afterPhoto)"
            :preview-src-list="[photoUrl(current.afterPhoto)]"
            fit="cover" /><RepairPhotoUploader
            v-else-if="!isComplete(current)"
            v-model="afterPhoto"
            purpose="AFTER"
            label="拍摄 / 上传修后照片"
            :disabled="submitting"
            @busy="photoBusy = $event" /><el-empty
            v-else
            :image-size="50"
            description="历史工单未附照片" /></section
      ></div>
      <p
        v-if="!isComplete(current)"
        class="legend"
        >完成维修并上传修后照片后，才能标记已受理。</p
      >
      <p v-else
        >办理人：{{ current.handledBy || '历史记录' }} · 办理时间：{{
          current.orderFinishTime || '—'
        }}</p
      >
      <template #footer
        ><el-button
          :disabled="submitting || photoBusy"
          @click="dialog = false"
          >关闭</el-button
        ><el-button
          v-if="!isComplete(current)"
          type="primary"
          :disabled="!afterPhoto || photoBusy"
          :loading="submitting"
          @click="complete"
          >标记已受理</el-button
        ></template
      >
    </el-dialog>
  </div>
</template>
<script>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import RepairPhotoUploader from '@/components/RepairPhotoUploader.vue';
export default {
  name: 'WorkerWorkbench',
  components: { RepairPhotoUploader },
  data: () => ({
    buildings: [],
    refreshing: false,
    refreshRequest: 0,
    selectedBuild: null,
    orders: [],
    ordersLoading: false,
    status: 'pending',
    pageNum: 1,
    total: 0,
    dialog: false,
    current: {},
    afterPhoto: '',
    photoBusy: false,
    submitting: false,
    timer: null,
    orderRequest: 0,
    disposed: false,
  }),
  computed: {
    pendingTotal() {
      return this.buildings.reduce((sum, b) => sum + b.pending, 0);
    },
    selectedName() {
      return (
        this.buildings.find((b) => b.dormBuildId === this.selectedBuild)?.name ||
        this.selectedBuild + '号楼'
      );
    },
  },
  created() {
    this.refresh();
    this.timer = setInterval(() => {
      if (!document.hidden && !this.submitting) this.refresh();
    }, 20000);
  },
  beforeUnmount() {
    this.disposed = true;
    clearInterval(this.timer);
    this.orderRequest++;
  },
  methods: {
    pulseStyle(count) {
      const n = Math.max(0, Number(count) || 0);
      return {
        '--pulse-duration': Math.max(1, 4.8 / (1 + (n - 1) * 0.32)) + 's',
        '--pulse-alpha': Math.min(0.5, 0.08 + n * 0.045),
        '--pulse-shadow': Math.min(0.65, 0.12 + n * 0.05),
      };
    },
    isComplete(row) {
      return ['完成', '已完成', '已受理'].includes(row.state);
    },
    photoUrl(name) {
      return '/api/repair/photos/' + encodeURIComponent(name);
    },
    async refresh(force = false) {
      if ((this.refreshing && force !== true) || this.disposed) return;
      const serial = ++this.refreshRequest;
      this.refreshing = true;
      try {
        const r = await request.get('/repair/buildings');
        if (this.disposed || serial !== this.refreshRequest) return;
        if (r.code !== '0') return ElMessage.error(r.msg);
        this.buildings = r.data || [];
        if (this.selectedBuild !== null) await this.loadOrders();
      } catch (e) {
        if (!this.disposed && serial === this.refreshRequest)
          ElMessage.error('工单概览加载失败，请刷新');
      } finally {
        if (serial === this.refreshRequest) this.refreshing = false;
      }
    },
    selectBuilding(id) {
      this.selectedBuild = id;
      this.pageNum = 1;
      this.loadOrders();
    },
    async loadOrders() {
      const serial = ++this.orderRequest;
      this.ordersLoading = true;
      try {
        const r = await request.get('/repair/workOrders', {
          params: { buildId: this.selectedBuild, status: this.status, pageNum: this.pageNum },
        });
        if (serial !== this.orderRequest || this.disposed) return;
        if (r.code !== '0') return ElMessage.error(r.msg);
        this.orders = r.data.records || [];
        this.total = r.data.total || 0;
        if (!this.orders.length && this.pageNum > 1) {
          this.pageNum--;
          return this.loadOrders();
        }
      } catch (e) {
        if (serial === this.orderRequest && !this.disposed) ElMessage.error('工单加载失败');
      } finally {
        if (serial === this.orderRequest) this.ordersLoading = false;
      }
    },
    openOrder(row) {
      this.current = { ...row };
      this.afterPhoto = '';
      this.photoBusy = false;
      this.dialog = true;
    },
    clearOrder() {
      this.current = {};
      this.afterPhoto = '';
      this.photoBusy = false;
    },
    async complete() {
      if (!this.afterPhoto || this.photoBusy || this.submitting) return;
      this.submitting = true;
      try {
        const r = await request.put('/repair/' + this.current.id + '/complete', {
          afterPhoto: this.afterPhoto,
        });
        if (r.code !== '0') {
          ElMessage.error(r.msg);
          await this.refresh(true);
          return;
        }
        this.dialog = false;
        ElMessage.success('已受理，工单办理完成');
        await this.refresh(true);
      } catch (e) {
        ElMessage.error('办理失败，请稍后重试');
      } finally {
        this.submitting = false;
      }
    },
  },
};
</script>
<style scoped>
.workbench {
  padding: 24px;
}
.page-heading,
.orders-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
h2 {
  margin: 8px 0;
  font-size: 28px;
}
.eyebrow {
  color: #0b756a;
  font-size: 13px;
}
.legend,
.page-heading p {
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.7;
}
.building-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 18px;
  margin: 24px 0;
}
.building-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
  padding: 22px;
  border: 1px solid #d7ecea;
  border-radius: 16px;
  background: var(--work-surface);
  text-align: left;
  color: var(--text-primary);
  cursor: pointer;
  font: inherit;
}
.building-card.selected,
.building-card:focus-visible {
  outline: 2px solid #23b7a4;
  outline-offset: 3px;
}
.building-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  background: #eef8f7;
  border-radius: 12px;
  font-size: 24px;
  color: #0b756a;
}
.pending-count {
  font-size: 30px;
  font-weight: 700;
}
.pending-count small {
  font-size: 13px;
  font-weight: 400;
}
.building-total {
  font-size: 12px;
  color: var(--text-secondary);
}
.has-pending {
  border-color: #e2a345;
  animation: building-breathe var(--pulse-duration) ease-in-out infinite;
}
.has-pending .pending-count {
  color: #a45b05;
}
@keyframes building-breathe {
  0%,
  100% {
    background: rgba(255, 222, 159, 0.07);
    box-shadow: 0 0 4px rgba(239, 164, 48, 0.04);
  }
  50% {
    background: rgba(255, 203, 105, var(--pulse-alpha));
    box-shadow: 0 0 23px rgba(239, 164, 48, var(--pulse-shadow));
  }
}
.orders-card {
  margin-top: 24px;
}
.orders-heading {
  margin-bottom: 18px;
  flex-wrap: wrap;
}
.el-pagination {
  margin-top: 18px;
}
.description {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  line-height: 1.8;
}
.photo-pair {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}
.photo-pair .el-image {
  width: 100%;
  height: 190px;
  border-radius: 10px;
}
@media (prefers-reduced-motion: reduce) {
  .has-pending {
    animation: none;
    background: rgba(255, 203, 105, var(--pulse-alpha));
    box-shadow: 0 0 14px rgba(239, 164, 48, var(--pulse-shadow));
  }
}
@media (max-width: 640px) {
  .workbench {
    padding: 14px;
  }
  .photo-pair {
    grid-template-columns: 1fr;
  }
  .page-heading {
    align-items: flex-start;
  }
}
@media (max-width: 768px) {
  .workbench {
    padding: 16px;
  }
  .page-heading {
    align-items: flex-start;
    gap: 12px;
  }
  .page-heading > div {
    min-width: 0;
  }
  .page-heading > .el-button {
    min-height: 44px;
    flex-shrink: 0;
  }
  h2 {
    font-size: 22px;
    line-height: 1.4;
    margin: 6px 0;
  }
  .building-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
    margin: 20px 0;
  }
  .building-card {
    min-width: 0;
    gap: 8px;
    padding: 14px 12px;
    border-radius: 12px;
  }
  .building-card strong,
  .building-total {
    overflow-wrap: anywhere;
  }
  .building-icon {
    width: 36px;
    height: 36px;
    font-size: 22px;
  }
  .pending-count {
    font-size: 26px;
  }
  .pending-count small {
    display: block;
    font-size: 12px;
  }
  .orders-card {
    margin-top: 20px;
  }
  .orders-heading {
    gap: 12px;
  }
  .orders-heading h3 {
    font-size: 17px;
    overflow-wrap: anywhere;
  }
  .orders-heading .el-radio-group {
    display: flex;
    width: 100%;
  }
  .orders-heading :deep(.el-radio-button) {
    flex: 1;
  }
  .orders-heading :deep(.el-radio-button__inner) {
    width: 100%;
    padding: 12px 8px;
  }
  .photo-pair {
    grid-template-columns: minmax(0, 1fr);
    gap: 18px;
  }
}
</style>
