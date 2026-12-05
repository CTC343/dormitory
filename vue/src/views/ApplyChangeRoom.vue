<template>
  <div class="student-page">
    <el-breadcrumb
      separator-icon="ArrowRight"
      class="page-breadcrumb"
    >
      <el-breadcrumb-item>申请调宿</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card class="form-card">
      <div class="form-heading">
        <div>
          <p class="eyebrow">换宿申请</p>
          <h2>填写目标房间与床位</h2>
        </div>
        <el-tag effect="light">待提交</el-tag>
      </div>

      <section class="vacancy-section">
        <h3>全校空床位</h3>
        <p>可以查看全校剩余床位；仅可选择与本人性别一致的楼宇。空床以审批时的实际情况为准。</p>
        <div class="vacancy-toolbar">
          <el-select
            v-model="selectedBuild"
            clearable
            placeholder="全部楼宇"
          >
            <el-option
              v-for="id in vacancyBuildings"
              :key="id"
              :value="id"
              :label="id + ' 号楼'"
            />
          </el-select>
          <el-button
            @click="loadVacancies"
            :loading="vacanciesLoading"
            >刷新空床</el-button
          >
        </div>
        <div
          v-loading="vacanciesLoading"
          class="vacancy-cards"
        >
          <el-empty
            v-if="!visibleVacancies.length"
            :image-size="64"
            description="暂无空床位"
          />
          <article
            v-for="row in visibleVacancies"
            :key="row.dormBuildId + '-' + row.dormRoomId"
            class="vacancy-card"
          >
            <div class="vacancy-card-heading">
              <strong>{{ row.dormBuildId }} 号楼 · {{ row.dormRoomId }} 室</strong>
              <el-tag :type="row.eligible ? 'success' : 'info'">{{
                row.eligible ? '可申请' : '不可申请'
              }}</el-tag>
            </div>
            <p>{{ row.buildingType }} · {{ row.floorNum }} 层</p>
            <div class="vacancy-bed-actions">
              <el-button
                v-for="bed in row.emptyBeds"
                :key="bed"
                :disabled="!row.eligible"
                :type="
                  form.towardsRoomId === row.dormRoomId && form.towardsBedId === bed
                    ? 'primary'
                    : ''
                "
                :aria-pressed="form.towardsRoomId === row.dormRoomId && form.towardsBedId === bed"
                @click="selectBed(row, bed)"
                >{{ bed }} 号床</el-button
              >
            </div>
          </article>
        </div>
        <el-table
          class="vacancy-table"
          :data="visibleVacancies"
          v-loading="vacanciesLoading"
          max-height="300"
          empty-text="暂无空床位"
        >
          <el-table-column
            prop="dormBuildId"
            label="楼宇"
            width="80"
          />
          <el-table-column
            prop="buildingType"
            label="楼宇类型"
            width="100"
          />
          <el-table-column
            prop="floorNum"
            label="楼层"
            width="80"
          />
          <el-table-column
            prop="dormRoomId"
            label="房间号"
            width="100"
          />
          <el-table-column
            label="空余床位（点击选择）"
            min-width="240"
          >
            <template #default="{ row }"
              ><el-button
                v-for="bed in row.emptyBeds"
                :key="bed"
                :disabled="!row.eligible"
                size="small"
                @click="selectBed(row, bed)"
                >{{ bed }} 号床</el-button
              ></template
            >
          </el-table-column>
          <el-table-column
            label="申请资格"
            width="160"
            ><template #default="{ row }"
              ><el-tag :type="row.eligible ? 'success' : 'info'">{{
                row.eligible ? '可申请' : '不可申请'
              }}</el-tag></template
            ></el-table-column
          >
        </el-table>
      </section>

      <el-alert
        :title="applicationDraftMessage"
        :type="applicationDraftState === 'error' ? 'warning' : 'info'"
        :closable="false"
        style="margin-bottom: 18px"
      />
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="112px"
        class="apply-form"
      >
        <div class="form-grid">
          <el-form-item
            label="学号"
            prop="username"
          >
            <el-input
              v-model="form.username"
              disabled
            />
          </el-form-item>
          <el-form-item
            label="姓名"
            prop="name"
          >
            <el-input
              v-model="form.name"
              disabled
            />
          </el-form-item>
          <el-form-item
            label="当前房间号"
            prop="currentRoomId"
          >
            <el-input
              v-model="form.currentRoomId"
              disabled
            />
          </el-form-item>
          <el-form-item
            label="当前床位号"
            prop="currentBedId"
          >
            <el-input
              v-model="form.currentBedId"
              disabled
            />
          </el-form-item>
          <el-form-item
            label="目标房间号"
            prop="towardsRoomId"
          >
            <el-input
              v-model.number="form.towardsRoomId"
              readonly
              placeholder="请从上方空床位列表选择"
            />
          </el-form-item>
          <el-form-item
            label="目标床位号"
            prop="towardsBedId"
          >
            <el-input
              v-model.number="form.towardsBedId"
              readonly
              placeholder="请从上方空床位列表选择"
            />
          </el-form-item>
        </div>

        <p>申请时间由系统在提交时自动记录。</p>

        <div class="form-actions">
          <el-button @click="resetApplyFields">重置</el-button>
          <el-button
            type="primary"
            @click="save"
            >提交申请</el-button
          >
        </div>
      </el-form>
    </el-card>
  </div>
</template>
<script src="@/assets/js/ApplyChangeRoom.js"></script>

<style scoped>
.vacancy-section {
  margin-bottom: 28px;
}
.vacancy-section p {
  color: var(--text-secondary);
  font-size: 13px;
}
.vacancy-toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 12px;
}
.vacancy-cards {
  display: none;
}
.student-page {
  padding: 20px;
}

.page-breadcrumb {
  margin-bottom: 16px;
}

.form-card {
  min-height: calc(100vh - 120px);
  border-radius: 8px;
}

.form-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 18px;
  border-bottom: 1px solid rgba(215, 236, 234, 0.86);
}

.eyebrow {
  margin: 0 0 6px;
  color: var(--text-secondary);
  font-size: 12px;
}

.form-heading h2 {
  margin: 0;
  color: var(--text-primary);
  font-size: 24px;
}

.apply-form {
  max-width: 820px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(240px, 1fr));
  gap: 4px 18px;
}

.apply-form :deep(.el-date-editor.el-input) {
  width: 100%;
  max-width: 360px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  max-width: 820px;
  padding-top: 8px;
}

@media (max-width: 768px) {
  .student-page {
    padding: 12px;
  }
  .page-breadcrumb {
    margin-bottom: 12px;
  }
  .form-card {
    min-height: 0;
  }
  .form-card :deep(.el-card__body) {
    padding: 16px;
  }
  .form-heading {
    gap: 8px;
    margin-bottom: 18px;
    padding-bottom: 14px;
  }
  .form-heading h2 {
    font-size: 21px;
    line-height: 1.4;
  }
  .vacancy-toolbar .el-select {
    flex: 1;
    min-width: 0;
  }
  .vacancy-toolbar .el-button {
    margin-left: 0;
  }
  .vacancy-table {
    display: none;
  }
  .vacancy-cards {
    display: grid;
    gap: 12px;
    max-height: 420px;
    overflow-y: auto;
    padding: 2px;
  }
  .vacancy-card {
    padding: 14px;
    border: 1px solid var(--border-light);
    border-radius: 12px;
    background: var(--bg-page);
  }
  .vacancy-card-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;
  }
  .vacancy-card-heading strong {
    min-width: 0;
    overflow-wrap: anywhere;
  }
  .vacancy-card-heading .el-tag {
    flex-shrink: 0;
  }
  .vacancy-card p {
    margin: 8px 0 12px;
  }
  .vacancy-bed-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  .vacancy-bed-actions .el-button {
    margin: 0;
    min-height: 40px;
  }
  .form-actions {
    display: grid;
    grid-template-columns: 1fr 2fr;
  }
  .form-actions .el-button {
    margin: 0;
    min-height: 44px;
  }
  .form-grid {
    grid-template-columns: minmax(0, 1fr);
  }

  .form-heading {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
