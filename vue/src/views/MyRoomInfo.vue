<template>
  <div class="student-page">
    <el-breadcrumb
      separator-icon="ArrowRight"
      class="page-breadcrumb"
    >
      <el-breadcrumb-item>我的宿舍</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card class="page-card">
      <el-empty
        v-if="!hasRoom"
        description="暂无宿舍信息"
      />

      <div
        v-else
        class="room-dashboard"
      >
        <section class="room-hero">
          <div>
            <p class="eyebrow">当前宿舍</p>
            <h2>{{ room.dormBuildId }} 号楼 {{ room.dormRoomId }} 室</h2>
            <p class="hero-subtitle">{{ room.floorNum }} 层 · {{ occupancyText }}</p>
          </div>
          <el-tag
            type="success"
            effect="light"
            size="large"
            >已入住</el-tag
          >
        </section>

        <section class="summary-grid">
          <div class="summary-item">
            <el-icon><office-building /></el-icon>
            <span>楼宇号</span>
            <strong>{{ room.dormBuildId }}</strong>
          </div>
          <div class="summary-item">
            <el-icon><home-filled /></el-icon>
            <span>房间号</span>
            <strong>{{ room.dormRoomId }}</strong>
          </div>
          <div class="summary-item">
            <el-icon><tickets /></el-icon>
            <span>楼层</span>
            <strong>{{ room.floorNum }}</strong>
          </div>
          <div class="summary-item">
            <el-icon><user-filled /></el-icon>
            <span>入住人数</span>
            <strong>{{ room.currentCapacity }}/{{ room.maxCapacity }}</strong>
          </div>
          <button
            type="button"
            class="summary-item utility-item electric utility-button"
            @click="openUsage('electric')"
          >
            <el-icon><tickets /></el-icon>
            <span>本月用电量</span>
            <strong>{{ monthlyElectricUsage }} kWh</strong>
            <small>查看历史 / 缴费</small>
          </button>
          <button
            type="button"
            class="summary-item utility-item water utility-button"
            @click="openUsage('water')"
          >
            <el-icon><tickets /></el-icon>
            <span>本月用水量</span>
            <strong>{{ monthlyWaterUsage }} 吨</strong>
            <small>查看历史 / 缴费</small>
          </button>
        </section>

        <section class="beds-section">
          <div class="section-heading">
            <h3>床位信息</h3>
          </div>

          <div class="bed-grid">
            <article
              v-for="bed in beds"
              :key="bed.key"
              class="bed-card"
              :class="{ 'is-mine': bed.isMine, 'is-empty': !bed.value }"
            >
              <div class="bed-icon">
                <el-icon><user /></el-icon>
              </div>
              <div class="bed-content">
                <span class="bed-label">{{ bed.label }}</span>
                <strong>{{ bed.displayName || '空床位' }}</strong>
                <small>{{ bed.isMine ? '我的床位' : bed.value ? '已入住' : '可入住' }}</small>
              </div>
            </article>
          </div>
        </section>
      </div>
    </el-card>
    <el-dialog
      append-to-body
      v-model="historyVisible"
      :title="utilityType === 'electric' ? '用电历史' : '用水历史'"
      width="min(760px, 94vw)"
    >
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        value-format="YYYY-MM-DD"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="max-width: 100%"
      />
      <p
        >所选日期用量：<strong
          >{{ historyTotal }} {{ utilityType === 'electric' ? 'kWh' : '吨' }}</strong
        ></p
      >
      <el-table
        v-loading="historyLoading"
        :data="filteredUsage"
        max-height="360"
        empty-text="所选日期暂无用量记录"
      >
        <el-table-column
          prop="collectTime"
          label="采集时间"
        />
        <el-table-column
          :prop="utilityType === 'electric' ? 'electricUsage' : 'waterUsage'"
          :label="utilityType === 'electric' ? '用电量（kWh）' : '用水量（吨）'"
        />
      </el-table>
      <template #footer
        ><el-button @click="historyVisible = false">关闭</el-button
        ><el-button
          type="primary"
          @click="openPayment"
          >缴纳水电费</el-button
        ></template
      >
    </el-dialog>
    <el-dialog
      append-to-body
      v-model="paymentVisible"
      title="模拟水电缴费"
      width="min(460px, 94vw)"
    >
      <p>{{ room.dormBuildId }} 号楼 {{ room.dormRoomId }} 室</p>
      <el-radio-group v-model="paymentType"
        ><el-radio label="electric">电费</el-radio
        ><el-radio label="water">水费</el-radio></el-radio-group
      >
      <p>选择缴纳金额</p>
      <el-radio-group v-model="paymentAmount">
        <el-radio-button :label="10">10 元</el-radio-button
        ><el-radio-button :label="20">20 元</el-radio-button
        ><el-radio-button :label="50">50 元</el-radio-button
        ><el-radio-button label="custom">自定义</el-radio-button>
      </el-radio-group>
      <el-input
        v-if="paymentAmount === 'custom'"
        v-model="customAmount"
        placeholder="请输入金额，最多两位小数"
        style="margin-top: 16px"
        ><template #append>元</template></el-input
      >
      <p style="color: #909399">仅模拟缴费，不会实际扣款。</p>
      <template #footer
        ><el-button @click="paymentVisible = false">取消</el-button
        ><el-button
          type="primary"
          @click="confirmPayment"
          >确认模拟缴费</el-button
        ></template
      >
    </el-dialog>
  </div>
</template>
<script src="@/assets/js/MyRoomInfo.js"></script>

<style scoped>
.utility-button {
  cursor: pointer;
  text-align: left;
  font: inherit;
}
.utility-button:hover,
.utility-button:focus-visible {
  outline: 2px solid #23b7a4;
}
.utility-button small {
  grid-column: 2;
  color: #0b756a;
  font-size: 12px;
}
.student-page {
  padding: 20px;
}

.page-breadcrumb {
  margin-bottom: 16px;
}

.page-card {
  min-height: calc(100vh - 120px);
  border-radius: 8px;
}

.room-dashboard {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.room-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 24px;
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(35, 183, 164, 0.14), rgba(64, 158, 255, 0.12));
  border: 1px solid rgba(35, 183, 164, 0.18);
}

.eyebrow {
  margin: 0 0 6px;
  font-size: 12px;
  color: var(--text-secondary);
}

.room-hero h2 {
  margin: 0;
  font-size: 28px;
  line-height: 1.25;
  color: var(--text-primary);
}

.hero-subtitle {
  margin: 8px 0 0;
  color: var(--text-secondary);
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(120px, 1fr));
  gap: 14px;
}

.summary-item {
  display: grid;
  grid-template-columns: 34px 1fr;
  gap: 2px 10px;
  align-items: center;
  padding: 16px;
  border: 1px solid rgba(215, 236, 234, 0.9);
  border-radius: 8px;
  background: var(--work-surface-nested);
}

.summary-item .el-icon {
  grid-row: span 2;
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: rgba(35, 183, 164, 0.12);
  color: #0b756a;
}

.summary-item span {
  color: var(--text-secondary);
  font-size: 12px;
}

.summary-item strong {
  color: var(--text-primary);
  font-size: 18px;
}

.summary-item.utility-item {
  border-color: rgba(64, 158, 255, 0.18);
  background: rgba(245, 251, 255, 0.32);
}

.summary-item.utility-item .el-icon {
  background: rgba(64, 158, 255, 0.12);
  color: #3178c6;
}

.summary-item.water {
  border-color: rgba(35, 183, 164, 0.2);
  background: rgba(242, 253, 250, 0.32);
}

.summary-item.water .el-icon {
  background: rgba(35, 183, 164, 0.14);
  color: #0b756a;
}

.beds-section {
  padding-top: 4px;
}

.section-heading {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.section-heading h3 {
  margin: 0;
  font-size: 18px;
  color: var(--text-primary);
}

.section-heading span {
  font-size: 12px;
  color: var(--text-secondary);
}

.bed-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(128px, 1fr));
  gap: 14px;
}

.bed-card {
  display: flex;
  gap: 12px;
  min-height: 108px;
  padding: 16px;
  border: 1px solid rgba(215, 236, 234, 0.9);
  border-radius: 8px;
  background: var(--work-surface-nested);
}

.bed-card.is-mine {
  border-color: rgba(35, 183, 164, 0.45);
  background: rgba(35, 183, 164, 0.13);
  box-shadow: 0 12px 26px rgba(35, 183, 164, 0.12);
}

.bed-card.is-empty {
  background: rgba(255, 255, 255, 0.56);
}

.bed-icon {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: rgba(64, 158, 255, 0.1);
  color: #3178c6;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.bed-card.is-mine .bed-icon {
  background: rgba(35, 183, 164, 0.2);
  color: #0b756a;
}

.bed-card.is-empty .bed-icon {
  background: rgba(144, 147, 153, 0.12);
  color: #909399;
}

.bed-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.bed-label,
.bed-content small {
  color: var(--text-secondary);
  font-size: 12px;
}

.bed-content strong {
  color: var(--text-primary);
  font-size: 16px;
  overflow-wrap: anywhere;
}

@media (max-width: 980px) {
  .summary-grid,
  .bed-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .student-page {
    padding: 12px;
  }
  .page-breadcrumb {
    margin-bottom: 12px;
  }
  .page-card {
    min-height: 0;
  }
  .page-card :deep(.el-card__body) {
    padding: 16px;
  }
  .room-dashboard {
    gap: 20px;
  }
  .room-hero {
    align-items: flex-start;
    padding: 18px 16px;
  }
  .room-hero > div {
    min-width: 0;
  }
  .room-hero h2 {
    font-size: 23px;
    line-height: 1.4;
    overflow-wrap: anywhere;
  }
  .room-hero .el-tag {
    flex-shrink: 0;
  }
  .hero-subtitle {
    font-size: 13px;
  }
  .summary-grid {
    gap: 10px;
  }
  .summary-item {
    min-width: 0;
    padding: 12px;
    grid-template-columns: 26px minmax(0, 1fr);
    gap: 4px 8px;
  }
  .summary-item .el-icon {
    width: 26px;
    height: 30px;
  }
  .summary-item strong {
    font-size: 18px;
    overflow-wrap: anywhere;
  }
  .summary-item.utility-item {
    grid-column: 1 / -1;
    grid-template-columns: 34px minmax(0, 1fr) auto;
    padding: 15px 12px;
  }
  .utility-item .el-icon {
    width: 34px;
    height: 34px;
  }
  .utility-item strong {
    grid-column: 3;
    grid-row: 1 / span 2;
    align-self: center;
    text-align: right;
  }
  .utility-button small {
    grid-column: 2;
  }
  .bed-grid {
    grid-template-columns: minmax(0, 1fr);
    gap: 10px;
  }
  .bed-card {
    min-height: 0;
    padding: 14px;
    align-items: center;
  }
  .bed-content {
    flex: 1;
    display: grid;
    grid-template-columns: minmax(0, 1fr) auto;
    align-items: center;
    gap: 4px 10px;
  }
  .bed-content strong {
    grid-row: 1 / span 2;
    grid-column: 2;
  }
  .bed-content small {
    grid-column: 1;
  }
}

@media (max-width: 360px) {
  .room-hero {
    flex-direction: column;
    gap: 10px;
  }
  .summary-item {
    grid-template-columns: minmax(0, 1fr);
  }
  .summary-item > .el-icon {
    display: none;
  }
  .summary-item.utility-item {
    grid-template-columns: minmax(0, 1fr) auto;
  }
  .utility-item strong {
    grid-column: 2;
  }
  .utility-button small {
    grid-column: 1;
  }
}
</style>
