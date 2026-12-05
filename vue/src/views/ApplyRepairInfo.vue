<template>
  <div class="student-page">
    <el-breadcrumb
      separator-icon="ArrowRight"
      class="page-breadcrumb"
    >
      <el-breadcrumb-item>报修申请</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="repair-layout">
      <el-card class="form-card">
        <div class="form-heading">
          <div>
            <p class="eyebrow">维修报修</p>
            <h2>填写报修内容</h2>
          </div>
          <el-tag effect="light">待提交</el-tag>
        </div>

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
          :disabled="aiLoading || manualLoading"
          label-width="112px"
          class="apply-form"
        >
          <div class="form-grid">
            <el-form-item
              label="楼宇号"
              prop="dormBuildId"
            >
              <el-input
                v-model="form.dormBuildId"
                disabled
              />
            </el-form-item>
            <el-form-item
              label="房间号"
              prop="dormRoomId"
            >
              <el-input
                v-model="form.dormRoomId"
                disabled
              />
            </el-form-item>
            <el-form-item
              label="申请人"
              prop="repairer"
            >
              <el-input
                v-model="form.repairer"
                disabled
              />
            </el-form-item>
            <el-form-item
              label="创建时间"
              prop="orderBuildTime"
            >
              <el-input
                model-value="提交时自动记录"
                disabled
              />
            </el-form-item>
          </div>

          <el-form-item
            label="标题"
            prop="title"
          >
            <el-input
              v-model="form.title"
              clearable
              maxlength="40"
              placeholder="请输入报修标题"
            />
          </el-form-item>
          <el-form-item
            label="内容"
            prop="content"
          >
            <el-input
              v-model="form.content"
              :autosize="{ minRows: 5, maxRows: 10 }"
              clearable
              placeholder="请描述需要维修的问题"
              maxlength="2000"
              show-word-limit
              type="textarea"
            />
          </el-form-item>

          <el-form-item
            label="现场照片"
            prop="beforePhoto"
            required
          >
            <RepairPhotoUploader
              v-model="form.beforePhoto"
              :disabled="aiLoading || manualLoading"
              @busy="photoBusy = $event"
            />
          </el-form-item>

          <el-alert
            v-if="aiResult && aiResult.requires_human_review"
            :closable="false"
            class="ai-risk-alert"
            show-icon
            title="该申请需要宿管人工复核，AI 不会直接创建正式工单。"
            type="warning"
          />

          <el-card
            v-if="aiResult"
            class="ai-analysis-card"
            shadow="never"
          >
            <template #header>
              <div class="analysis-header">
                <strong>AI 辅助分析</strong>
                <el-tag :type="urgencyTag(aiResult.urgency)">{{
                  urgencyName(aiResult.urgency)
                }}</el-tag>
              </div>
            </template>
            <el-descriptions
              class="analysis-summary"
              :column="2"
              border
            >
              <el-descriptions-item label="问题类别">{{
                aiResult.category_name
              }}</el-descriptions-item>
              <el-descriptions-item label="置信度">{{
                confidencePercent(aiResult.confidence)
              }}</el-descriptions-item>
              <el-descriptions-item label="建议部门">{{
                aiResult.suggested_department_name || '待人工选择'
              }}</el-descriptions-item>
              <el-descriptions-item label="分析状态">{{ aiResult.status }}</el-descriptions-item>
            </el-descriptions>
            <div class="analysis-section">
              <h4>处理建议</h4>
              <ol v-if="aiResult.recommended_actions && aiResult.recommended_actions.length">
                <li
                  v-for="action in aiResult.recommended_actions"
                  :key="action"
                  >{{ action }}</li
                >
              </ol>
              <el-empty
                v-else
                :image-size="56"
                description="缺少可靠 SOP 依据，已转人工处理"
              />
            </div>
            <div
              v-if="aiResult.review_reasons && aiResult.review_reasons.length"
              class="analysis-section"
            >
              <h4>复核原因</h4>
              <el-tag
                v-for="reason in aiResult.review_reasons"
                :key="reason"
                class="reason-tag"
                type="danger"
              >
                {{ reason }}
              </el-tag>
            </div>
            <div class="analysis-section">
              <h4>SOP 来源</h4>
              <el-table
                v-if="aiResult.sources && aiResult.sources.length"
                :data="aiResult.sources"
                size="small"
              >
                <el-table-column
                  label="文档"
                  prop="document"
                />
                <el-table-column
                  label="章节"
                  prop="section"
                />
                <el-table-column
                  label="相关度"
                  width="100"
                >
                  <template #default="scope">{{ confidencePercent(scope.row.score) }}</template>
                </el-table-column>
              </el-table>
              <span
                v-else
                class="muted-text"
                >没有检索到可引用的 SOP。</span
              >
            </div>
            <div class="analysis-feedback">
              <span>这次分析有帮助吗？</span>
              <el-button
                text
                type="success"
                @click="submitFeedback(aiResult.request_id, 'UP')"
                >👍 有帮助</el-button
              >
              <el-button
                text
                type="danger"
                @click="openDownFeedback(aiResult.request_id)"
                >👎 需改进</el-button
              >
            </div>
          </el-card>

          <div class="form-actions">
            <el-button
              :disabled="photoBusy || aiLoading || manualLoading"
              @click="resetApplyFields"
              >重置</el-button
            >
            <el-button
              :loading="aiLoading"
              :disabled="photoBusy || manualLoading"
              type="primary"
              @click="analyzeAndSubmit"
              >AI 分析并提交审核</el-button
            >
            <el-button
              :loading="manualLoading"
              :disabled="photoBusy || aiLoading"
              type="success"
              plain
              @click="save"
              >直接提交人工报修</el-button
            >
          </div>
        </el-form>
      </el-card>
      <aside class="worker-directory"
        ><el-card>
          <template #header
            ><div class="analysis-header"
              ><strong>维修工联系方式</strong
              ><el-button
                text
                @click="loadWorkers"
                >刷新</el-button
              ></div
            ></template
          >
          <div v-loading="directoryLoading">
            <el-empty
              v-if="!workers.length"
              :image-size="65"
              description="暂无维修工信息"
            />
            <article
              v-for="(worker, index) in workers"
              :key="index"
              class="worker-contact"
              ><strong>{{ worker.name }}</strong
              ><a :href="'tel:' + worker.phoneNum">{{ worker.phoneNum }}</a></article
            >
          </div>
        </el-card></aside
      >
    </div>

    <el-card class="history-card">
      <template #header
        ><div class="analysis-header"
          ><strong>我的报修工单</strong
          ><el-button
            text
            @click="loadOrders"
            >刷新</el-button
          ></div
        ></template
      >
      <div
        v-loading="ordersLoading"
        class="mobile-records"
      >
        <el-empty
          v-if="!orders.length"
          :image-size="64"
          description="暂无正式报修工单"
        />
        <article
          v-for="order in orders"
          :key="order.id"
          class="record-card"
        >
          <div class="record-heading"
            ><h3>{{ order.title }}</h3
            ><el-tag>{{ order.state }}</el-tag></div
          >
          <dl
            ><div
              ><dt>提交时间</dt><dd>{{ order.orderBuildTime || '—' }}</dd></div
            ><div
              ><dt>办理时间</dt><dd>{{ order.orderFinishTime || '待办理' }}</dd></div
            ></dl
          >
          <el-button
            @click="
              repairDetail = order;
              repairDetailDialog = true;
            "
            >查看详情与照片</el-button
          >
        </article>
      </div>
      <el-table
        class="history-table"
        :data="orders"
        v-loading="ordersLoading"
        empty-text="暂无正式报修工单"
      >
        <el-table-column
          prop="title"
          label="问题"
        /><el-table-column
          prop="orderBuildTime"
          label="提交时间"
          min-width="165"
        />
        <el-table-column
          prop="state"
          label="状态"
          width="110"
        /><el-table-column
          prop="orderFinishTime"
          label="办理时间"
          min-width="165"
        />
        <el-table-column
          label="详情"
          width="120"
          ><template #default="{ row }"
            ><el-button
              size="small"
              @click="
                repairDetail = row;
                repairDetailDialog = true;
              "
              >查看照片</el-button
            ></template
          ></el-table-column
        >
      </el-table>
      <el-pagination
        v-model:current-page="ordersPage"
        :pager-count="5"
        :page-size="10"
        :total="ordersTotal"
        layout="total, prev, pager, next"
        @current-change="loadOrders"
      />
    </el-card>
    <el-dialog
      append-to-body
      v-model="repairDetailDialog"
      title="报修详情"
      width="min(680px,94vw)"
      ><h3>{{ repairDetail.title }}</h3
      ><p style="white-space: pre-wrap">{{ repairDetail.content }}</p
      ><RepairPhotos
        :before-photo="repairDetail.beforePhoto"
        :after-photo="repairDetail.afterPhoto"
    /></el-dialog>

    <el-card class="history-card">
      <template #header>
        <div class="analysis-header">
          <strong>我的 AI 报修申请</strong>
          <el-button
            text
            type="primary"
            @click="loadMine"
            >刷新</el-button
          >
        </div>
      </template>
      <div class="mobile-records">
        <el-empty
          v-if="!myRequests.length"
          :image-size="64"
          description="暂无 AI 报修申请"
        />
        <article
          v-for="item in myRequests"
          :key="item.requestId"
          class="record-card"
        >
          <div class="record-heading"
            ><h3>{{ item.title }}</h3
            ><el-tag :type="requestStatusType(item.status)">{{
              requestStatusName(item.status)
            }}</el-tag></div
          >
          <dl>
            <div
              ><dt>提交时间</dt><dd>{{ item.createdAt || '—' }}</dd></div
            >
            <div
              ><dt>类别</dt><dd>{{ item.category }}</dd></div
            >
            <div
              ><dt>紧急程度</dt><dd>{{ urgencyName(item.urgency) }}</dd></div
            >
            <div
              ><dt>工单号</dt><dd>{{ item.repairId || '待审核' }}</dd></div
            >
            <div v-if="item.operatorComment"
              ><dt>审核备注</dt><dd>{{ item.operatorComment }}</dd></div
            >
          </dl>
          <div class="record-actions">
            <el-button
              type="success"
              plain
              @click="submitFeedback(item.requestId, 'UP')"
              >有帮助</el-button
            >
            <el-button @click="openDownFeedback(item.requestId)">反馈问题</el-button>
          </div>
        </article>
      </div>
      <el-table
        class="history-table"
        :data="myRequests"
        empty-text="暂无 AI 报修申请"
      >
        <el-table-column
          label="提交时间"
          prop="createdAt"
          width="170"
        />
        <el-table-column
          label="标题"
          prop="title"
        />
        <el-table-column
          label="类别"
          prop="category"
          width="150"
        />
        <el-table-column
          label="紧急程度"
          prop="urgency"
          width="130"
        />
        <el-table-column
          label="状态"
          width="120"
        >
          <template #default="scope">
            <el-tag :type="requestStatusType(scope.row.status)">{{
              requestStatusName(scope.row.status)
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="工单号"
          prop="repairId"
          width="100"
        />
        <el-table-column
          label="审核备注"
          prop="operatorComment"
        />
        <el-table-column
          label="反馈"
          width="150"
        >
          <template #default="scope">
            <el-button
              text
              type="success"
              @click="submitFeedback(scope.row.requestId, 'UP')"
              >赞</el-button
            >
            <el-button
              text
              type="danger"
              @click="openDownFeedback(scope.row.requestId)"
              >踩</el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      append-to-body
      v-model="feedbackDialog"
      title="反馈 AI 分析问题"
      width="480px"
    >
      <el-form label-width="90px">
        <el-form-item
          label="错误类型"
          required
        >
          <el-select
            v-model="feedbackForm.reason"
            style="width: 100%"
          >
            <el-option
              v-for="item in feedbackReasons"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预期类别">
          <el-select
            v-model="feedbackForm.expected_category"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="item in categoryOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明">
          <el-input
            v-model="feedbackForm.comment"
            :rows="3"
            maxlength="500"
            show-word-limit
            type="textarea"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedbackDialog = false">取消</el-button>
        <el-button
          type="primary"
          @click="submitDownFeedback"
          >提交反馈</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>
<script src="@/assets/js/ApplyRepairInfo.js"></script>

<style scoped>
.mobile-records {
  display: none;
}
.repair-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 20px;
  align-items: start;
}
.worker-directory {
  position: sticky;
  top: 20px;
}
.worker-contact {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 16px 0;
  border-bottom: 1px solid #e4eeee;
}
.worker-contact:last-child {
  border: 0;
}
.worker-contact a {
  color: #0b756a;
  text-decoration: none;
}
@media (max-width: 1100px) {
  .repair-layout {
    grid-template-columns: 1fr;
  }
  .worker-directory {
    position: static;
  }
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

.apply-form :deep(.el-date-editor.el-input),
.apply-form :deep(.el-textarea),
.apply-form :deep(.el-input) {
  width: 100%;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  max-width: 820px;
  padding-top: 8px;
}

.ai-risk-alert,
.ai-analysis-card,
.history-card {
  margin-top: 18px;
}

.analysis-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.analysis-section {
  margin-top: 18px;
}

.analysis-section h4 {
  margin: 0 0 10px;
}

.analysis-section ol {
  margin: 0;
  padding-left: 22px;
  line-height: 1.8;
}

.reason-tag {
  margin: 0 8px 8px 0;
}

.muted-text {
  color: var(--text-secondary);
}

.analysis-feedback {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color, #ebeef5);
}

@media (max-width: 768px) {
  .student-page {
    padding: 12px;
  }
  .page-breadcrumb {
    margin-bottom: 12px;
  }
  .repair-layout {
    gap: 16px;
  }
  .form-card {
    min-height: 0;
  }
  .form-card :deep(.el-card__body),
  .history-card :deep(.el-card__body),
  .worker-directory :deep(.el-card__body) {
    padding: 16px;
  }
  .ai-analysis-card :deep(.el-card__body) {
    padding: 12px;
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
  .form-actions {
    flex-direction: column;
    gap: 10px;
  }
  .form-actions .el-button {
    width: 100%;
    min-height: 44px;
    margin: 0;
  }
  .form-actions .el-button:first-child {
    order: 1;
  }
  .analysis-header {
    gap: 8px;
    flex-wrap: wrap;
  }
  .analysis-summary :deep(.el-descriptions__table tr) {
    display: grid;
    grid-template-columns: 86px minmax(0, 1fr);
  }
  .analysis-summary :deep(.el-descriptions__cell) {
    min-width: 0;
    overflow-wrap: anywhere;
  }
  .analysis-feedback {
    flex-wrap: wrap;
    justify-content: flex-start;
  }
  .analysis-feedback > span {
    flex-basis: 100%;
  }
  .analysis-feedback .el-button {
    margin: 0;
  }
  .reason-tag {
    height: auto;
    white-space: normal;
    line-height: 1.5;
    padding: 5px 8px;
  }
  .worker-contact {
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
  }
  .worker-contact strong,
  .worker-contact a {
    overflow-wrap: anywhere;
    min-width: 0;
  }
  .worker-contact a {
    padding: 7px 0;
  }
  .history-table {
    display: none;
  }
  .mobile-records {
    display: grid;
    gap: 12px;
  }
  .record-card {
    min-width: 0;
    padding: 14px;
    border: 1px solid var(--border-light);
    border-radius: 12px;
    background: var(--bg-page);
  }
  .record-heading {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
    gap: 10px;
  }
  .record-heading h3 {
    margin: 0;
    min-width: 0;
    font-size: 15px;
    line-height: 1.6;
    overflow-wrap: anywhere;
  }
  .record-heading .el-tag {
    flex-shrink: 0;
  }
  .record-card dl {
    display: grid;
    gap: 7px;
    margin: 12px 0;
    font-size: 12px;
  }
  .record-card dl > div {
    display: grid;
    grid-template-columns: 60px minmax(0, 1fr);
    gap: 8px;
  }
  .record-card dt {
    color: var(--text-secondary);
  }
  .record-card dd {
    margin: 0;
    overflow-wrap: anywhere;
  }
  .record-card > .el-button {
    width: 100%;
    min-height: 40px;
  }
  .record-actions {
    display: flex;
    gap: 10px;
  }
  .record-actions .el-button {
    flex: 1;
    min-width: 0;
    margin: 0;
    min-height: 40px;
  }
  .history-card .el-pagination {
    margin-top: 16px;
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
