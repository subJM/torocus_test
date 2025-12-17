<template>
  <div class="chat-moderation p_page">
    <ACard class="filter-card" :bordered="false">
      <AForm layout="inline">
        <AFormItem :label="$t('chatModeration.filters.keyword')">
          <AInput
            v-model="conversationFilters.keyword"
            :placeholder="$t('chatModeration.filters.keyword').toString()"
            allow-clear
          />
        </AFormItem>
        <AFormItem :label="$t('chatModeration.filters.type')">
          <ASelect
            v-model="conversationFilters.type"
            style="width: 140px"
            allow-clear
            :placeholder="$t('chatModeration.type.all').toString()"
          >
            <ASelectOption value="DIRECT">
              {{ $t('chatModeration.type.direct') }}
            </ASelectOption>
            <ASelectOption value="GROUP">
              {{ $t('chatModeration.type.group') }}
            </ASelectOption>
          </ASelect>
        </AFormItem>
        <AFormItem :label="$t('chatModeration.filters.date')">
          <ARangePicker
            v-model="conversationFilters.dateRange"
            format="YYYY-MM-DD"
            :allow-clear="true"
          />
        </AFormItem>
        <AFormItem>
          <AButton
            type="primary"
            icon="search"
            @click="handleConversationSearch"
          >
            {{ $t('chatModeration.filters.search') }}
          </AButton>
        </AFormItem>
        <AFormItem>
          <AButton @click="handleConversationReset">
            {{ $t('chatModeration.filters.reset') }}
          </AButton>
        </AFormItem>
      </AForm>
    </ACard>

    <ARow :gutter="16">
      <ACol :span="7">
        <ACard
          class="conversation-card"
          :title="$t('chatModeration.conversations.listTitle')"
        >
          <ATable
            size="middle"
            :columns="conversationColumns"
            :data-source="conversationList"
            :loading="loading.conversations"
            :pagination="conversationPaginationConfig"
            row-key="conversationId"
            :custom-row="conversationRowEvents"
            :row-class-name="conversationRowClass"
            @change="handleConversationTableChange"
          />
        </ACard>
      </ACol>
      <ACol :span="17">
        <ACard
          v-if="selectedConversationId"
          class="detail-card"
          :title="detailTitle"
          :loading="loading.overview"
        >
          <div v-if="conversationOverview" class="overview-grid">
            <div class="overview-item">
              <span class="label">
                {{ $t('chatModeration.overview.createdBy') }}
              </span>
              <span class="value">
                {{ conversationOverview.createdBy || '-' }}
              </span>
            </div>
            <div class="overview-item">
              <span class="label">
                {{ $t('chatModeration.overview.createdAt') }}
              </span>
              <span class="value">
                {{ formatDateTime(conversationOverview.createdAt) }}
              </span>
            </div>
            <div class="overview-item">
              <span class="label">
                {{ $t('chatModeration.overview.updatedAt') }}
              </span>
              <span class="value">
                {{ formatDateTime(conversationOverview.updatedAt) }}
              </span>
            </div>
            <div class="overview-item">
              <span class="label">
                {{ $t('chatModeration.overview.lastMessageAt') }}
              </span>
              <span class="value">
                {{ formatDateTime(conversationOverview.lastMessageAt) }}
              </span>
            </div>
            <div class="overview-item">
              <span class="label">
                {{ $t('chatModeration.overview.totalMessages') }}
              </span>
              <span class="value">
                {{ conversationOverview.totalMessageCount || 0 }}
              </span>
            </div>
            <div class="overview-item">
              <span class="label">
                {{ $t('chatModeration.conversations.columns.participants') }}
              </span>
              <span class="value">
                {{ conversationOverview.participantCount || 0 }}
              </span>
            </div>
          </div>

          <ATabs :active-key="activeTab" @change="handleTabChange">
            <ATabPane
              key="statistics"
              :tab="$t('chatModeration.tabs.statistics').toString()"
            >
              <div class="statistics-dashboard">
                <ARow :gutter="16" class="stats-cards">
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{
                            $t('chatModeration.statistics.activeConversations')
                          }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.activeConversations || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{ $t('chatModeration.statistics.todayMessages') }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.todayMessages || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{ $t('chatModeration.statistics.pendingReports') }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.pendingReports || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{
                            $t('chatModeration.statistics.reportResolutionRate')
                          }}
                        </div>
                        <div class="stat-value">
                          {{
                            (statistics.reportResolutionRate || 0).toFixed(1)
                          }}%
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                </ARow>

                <ARow :gutter="16" class="stats-cards" style="margin-top: 16px">
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{ $t('chatModeration.statistics.weeklyMessages') }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.weeklyMessages || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{ $t('chatModeration.statistics.monthlyMessages') }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.monthlyMessages || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{ $t('chatModeration.statistics.blockedUsers') }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.blockedUsers || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                  <ACol :span="6">
                    <ACard :bordered="false" class="stat-card">
                      <div class="stat-item">
                        <div class="stat-label">
                          {{ $t('chatModeration.statistics.mutedMembers') }}
                        </div>
                        <div class="stat-value">
                          {{ statistics.mutedMembers || 0 }}
                        </div>
                      </div>
                    </ACard>
                  </ACol>
                </ARow>

                <ACard
                  style="margin-top: 16px"
                  :title="$t('chatModeration.statistics.messageTrend')"
                >
                  <div class="trend-controls">
                    <AForm layout="inline">
                      <AFormItem
                        :label="$t('chatModeration.statistics.dateRange')"
                      >
                        <ARangePicker
                          v-model="trendDateRange"
                          format="YYYY-MM-DD"
                          @change="handleTrendDateChange"
                        />
                      </AFormItem>
                      <AFormItem
                        :label="$t('chatModeration.statistics.trendType')"
                      >
                        <ASelect
                          v-model="trendType"
                          style="width: 120px"
                          @change="loadTrend"
                        >
                          <ASelectOption value="daily">
                            {{ $t('chatModeration.statistics.daily') }}
                          </ASelectOption>
                          <ASelectOption value="weekly">
                            {{ $t('chatModeration.statistics.weekly') }}
                          </ASelectOption>
                        </ASelect>
                      </AFormItem>
                      <AFormItem>
                        <AButton type="primary" @click="loadTrend">
                          {{ $t('chatModeration.filters.search') }}
                        </AButton>
                      </AFormItem>
                    </AForm>
                  </div>
                  <div id="messageTrendChart" style="height: 300px" />
                </ACard>

                <ARow :gutter="16" style="margin-top: 16px">
                  <ACol :span="12">
                    <ACard
                      :title="$t('chatModeration.statistics.reportTypeStats')"
                    >
                      <div id="reportTypeChart" style="height: 300px" />
                    </ACard>
                  </ACol>
                  <ACol :span="12">
                    <ACard :title="$t('chatModeration.statistics.anomalies')">
                      <div class="anomaly-controls">
                        <AForm layout="inline">
                          <AFormItem
                            :label="$t('chatModeration.statistics.threshold')"
                          >
                            <AInputNumber
                              v-model="anomalyThreshold"
                              :min="10"
                              :max="1000"
                              style="width: 100px"
                            />
                          </AFormItem>
                          <AFormItem
                            :label="$t('chatModeration.statistics.timeWindow')"
                          >
                            <AInputNumber
                              v-model="anomalyTimeWindow"
                              :min="5"
                              :max="1440"
                              style="width: 100px"
                            />
                          </AFormItem>
                          <AFormItem>
                            <AButton type="primary" @click="loadAnomalies">
                              {{ $t('chatModeration.filters.search') }}
                            </AButton>
                          </AFormItem>
                        </AForm>
                      </div>
                      <ATable
                        size="small"
                        :columns="anomalyColumns"
                        :data-source="anomalyList"
                        :loading="loading.anomalies"
                        :pagination="false"
                        row-key="id"
                      >
                        <span slot="createdAt" slot-scope="text">
                          {{ formatDateTime(text) }}
                        </span>
                      </ATable>
                    </ACard>
                  </ACol>
                </ARow>
              </div>
            </ATabPane>

            <ATabPane
              key="messages"
              :tab="$t('chatModeration.tabs.messages').toString()"
            >
              <div class="tab-toolbar">
                <AForm layout="inline">
                  <AFormItem
                    :label="$t('chatModeration.messages.filters.senderId')"
                  >
                    <AInputNumber
                      v-model="messageFilters.senderId"
                      :min="0"
                      :placeholder="
                        $t(
                          'chatModeration.messages.filters.senderId'
                        ).toString()
                      "
                      style="width: 130px"
                    />
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.messages.filters.messageType')"
                  >
                    <ASelect
                      v-model="messageFilters.messageType"
                      allow-clear
                      style="width: 140px"
                    >
                      <ASelectOption value="TEXT">
                        TEXT
                      </ASelectOption>
                      <ASelectOption value="IMAGE">
                        IMAGE
                      </ASelectOption>
                      <ASelectOption value="VIDEO">
                        VIDEO
                      </ASelectOption>
                      <ASelectOption value="AUDIO">
                        AUDIO
                      </ASelectOption>
                      <ASelectOption value="FILE">
                        FILE
                      </ASelectOption>
                    </ASelect>
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.messages.filters.search')"
                  >
                    <AInput
                      v-model="messageFilters.search"
                      allow-clear
                      style="width: 180px"
                    />
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.messages.filters.dateRange')"
                  >
                    <ARangePicker
                      v-model="messageFilters.dateRange"
                      show-time
                      format="YYYY-MM-DD HH:mm"
                    />
                  </AFormItem>
                  <AFormItem>
                    <AButton
                      type="primary"
                      icon="search"
                      @click="handleMessageSearch"
                    >
                      {{ $t('chatModeration.filters.search') }}
                    </AButton>
                  </AFormItem>
                  <AFormItem>
                    <AButton @click="handleMessageReset">
                      {{ $t('chatModeration.filters.reset') }}
                    </AButton>
                  </AFormItem>
                </AForm>
              </div>
              <ATable
                size="middle"
                :columns="messageColumns"
                :data-source="messageList"
                :loading="loading.messages"
                :pagination="messagePaginationConfig"
                row-key="id"
                @change="handleMessageTableChange"
              >
                <span slot="content" slot-scope="text">
                  <span class="content-preview">
                    {{ text || '-' }}
                  </span>
                </span>
                <span slot="media" slot-scope="text">
                  <a v-if="text" :href="text" target="_blank">
                    {{ text }}
                  </a>
                  <span v-else>
                    -
                  </span>
                </span>
                <span slot="createdAt" slot-scope="text">
                  {{ formatDateTime(text) }}
                </span>
              </ATable>
            </ATabPane>

            <ATabPane
              key="members"
              :tab="$t('chatModeration.tabs.members').toString()"
            >
              <div class="tab-toolbar">
                <AForm layout="inline">
                  <AFormItem
                    :label="$t('chatModeration.members.filters.userId')"
                  >
                    <AInputNumber
                      v-model="memberFilters.userId"
                      :min="0"
                      style="width: 130px"
                      allow-clear
                    />
                  </AFormItem>
                  <AFormItem :label="$t('chatModeration.members.filters.role')">
                    <ASelect
                      v-model="memberFilters.role"
                      allow-clear
                      style="width: 140px"
                    >
                      <ASelectOption value="OWNER">
                        {{ $t('chatModeration.members.roles.owner') }}
                      </ASelectOption>
                      <ASelectOption value="MEMBER">
                        {{ $t('chatModeration.members.roles.member') }}
                      </ASelectOption>
                    </ASelect>
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.members.filters.muteStatus')"
                  >
                    <ASelect
                      v-model="memberFilters.muteStatus"
                      allow-clear
                      style="width: 140px"
                    >
                      <ASelectOption value="MUTED">
                        {{ $t('chatModeration.members.muteStatus.muted') }}
                      </ASelectOption>
                      <ASelectOption value="NOT_MUTED">
                        {{ $t('chatModeration.members.muteStatus.notMuted') }}
                      </ASelectOption>
                    </ASelect>
                  </AFormItem>
                  <AFormItem>
                    <AButton
                      type="primary"
                      icon="search"
                      @click="handleMemberSearch"
                    >
                      {{ $t('chatModeration.filters.search') }}
                    </AButton>
                  </AFormItem>
                  <AFormItem>
                    <AButton @click="handleMemberReset">
                      {{ $t('chatModeration.filters.reset') }}
                    </AButton>
                  </AFormItem>
                </AForm>
              </div>
              <ATable
                size="middle"
                :columns="memberColumns"
                :data-source="memberList"
                :loading="loading.members"
                :pagination="false"
                row-key="userId"
              >
                <span slot="role" slot-scope="text, record">
                  <ATag v-if="text === 'OWNER'" color="orange">
                    {{ $t('chatModeration.members.roles.owner') }}
                  </ATag>
                  <ATag v-else color="blue">
                    {{ $t('chatModeration.members.roles.member') }}
                  </ATag>
                </span>
                <span slot="joinedAt" slot-scope="text">
                  {{ formatDateTime(text) }}
                </span>
                <span slot="mutedUntil" slot-scope="text, record">
                  <ATag v-if="isMemberMuted(record)" color="red">
                    {{ $t('chatModeration.members.muteStatus.muted') }}
                  </ATag>
                  <span v-else>
                    {{ formatDateTime(text) || '-' }}
                  </span>
                </span>
                <template slot="actions" slot-scope="{ text, record }">
                  <ASpace split="|">
                    <APopconfirm
                      :title="
                        $t('chatModeration.members.actions.kick').toString() +
                          '?'
                      "
                      @confirm="() => handleKick(record)"
                    >
                      <AButton type="link" size="small" class="m-btn">
                        {{ $t('chatModeration.members.actions.kick') }}
                      </AButton>
                    </APopconfirm>
                    <AButton
                      type="link"
                      size="small"
                      class="m-btn"
                      @click="() => openMuteModal(record)"
                    >
                      {{
                        record.mutedUntil && isMemberMuted(record)
                          ? $t('chatModeration.members.actions.unmute')
                          : $t('chatModeration.members.actions.mute')
                      }}
                    </AButton>
                    <AButton
                      type="link"
                      size="small"
                      danger
                      class="m-btn"
                      @click="() => openBlockModal(record, 'block')"
                    >
                      {{ $t('chatModeration.members.actions.block') }}
                    </AButton>
                    <AButton
                      type="link"
                      size="small"
                      class="m-btn"
                      @click="() => openBlockModal(record, 'unblock')"
                    >
                      {{ $t('chatModeration.members.actions.unblock') }}
                    </AButton>
                  </ASpace>
                </template>
              </ATable>
            </ATabPane>

            <ATabPane
              key="reports"
              :tab="$t('chatModeration.tabs.reports').toString()"
            >
              <div class="tab-toolbar">
                <AForm layout="inline">
                  <AFormItem
                    :label="$t('chatModeration.reports.filters.status')"
                  >
                    <ASelect
                      v-model="reportFilters.status"
                      allow-clear
                      style="width: 140px"
                    >
                      <ASelectOption value="PENDING">
                        {{ $t('chatModeration.status.pending') }}
                      </ASelectOption>
                      <ASelectOption value="RESOLVED">
                        {{ $t('chatModeration.status.resolved') }}
                      </ASelectOption>
                      <ASelectOption value="REJECTED">
                        {{ $t('chatModeration.status.rejected') }}
                      </ASelectOption>
                    </ASelect>
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.reports.filters.reporterId')"
                  >
                    <AInputNumber
                      v-model="reportFilters.reporterId"
                      :min="0"
                      style="width: 130px"
                    />
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.reports.filters.accusedUserId')"
                  >
                    <AInputNumber
                      v-model="reportFilters.accusedUserId"
                      :min="0"
                      style="width: 130px"
                    />
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.reports.filters.search')"
                  >
                    <AInput
                      v-model="reportFilters.search"
                      allow-clear
                      style="width: 160px"
                    />
                  </AFormItem>
                  <AFormItem
                    :label="$t('chatModeration.reports.filters.dateRange')"
                  >
                    <ARangePicker
                      v-model="reportFilters.dateRange"
                      show-time
                      format="YYYY-MM-DD HH:mm"
                    />
                  </AFormItem>
                  <AFormItem>
                    <AButton
                      type="primary"
                      icon="search"
                      @click="handleReportSearch"
                    >
                      {{ $t('chatModeration.filters.search') }}
                    </AButton>
                  </AFormItem>
                  <AFormItem>
                    <AButton @click="handleReportReset">
                      {{ $t('chatModeration.filters.reset') }}
                    </AButton>
                  </AFormItem>
                </AForm>
              </div>
              <ATable
                size="middle"
                :columns="reportColumns"
                :data-source="reportList"
                :loading="loading.reports"
                :pagination="reportPaginationConfig"
                row-key="id"
                @change="handleReportTableChange"
              >
                <span slot="createdAt" slot-scope="text">
                  {{ formatDateTime(text) }}
                </span>
                <span slot="handledAt" slot-scope="text">
                  {{ formatDateTime(text) || '-' }}
                </span>
                <span slot="notificationChannel" slot-scope="text">
                  {{ formatChannel(text) }}
                </span>
                <span slot="notifiedAt" slot-scope="text">
                  {{ formatDateTime(text) || '-' }}
                </span>
                <span slot="notificationMessage" slot-scope="text">
                  <ATooltip v-if="text">
                    <template slot="title">
                      {{ text }}
                    </template>
                    <span class="content-preview">
                      {{ text }}
                    </span>
                  </ATooltip>
                  <span v-else>
                    -
                  </span>
                </span>
                <span slot="actions" slot-scope="record">
                  <ASpace>
                    <a @click="() => openReportModal(record, 'RESOLVED')">
                      {{ $t('chatModeration.reports.actions.resolve') }}
                    </a>
                    <a @click="() => openReportModal(record, 'REJECTED')">
                      {{ $t('chatModeration.reports.actions.reject') }}
                    </a>
                  </ASpace>
                </span>
              </ATable>
            </ATabPane>
          </ATabs>
        </ACard>
        <ACard v-else class="detail-card placeholder" :bordered="false">
          <div class="detail-placeholder">
            {{ $t('chatModeration.placeholder.selectConversation') }}
          </div>
        </ACard>
      </ACol>
    </ARow>

    <AModal
      :visible="muteModalVisible"
      :title="$t('chatModeration.members.muteModal.title')"
      :confirm-loading="loading.mute"
      destroy-on-close
      @ok="submitMute"
      @cancel="closeMuteModal"
    >
      <AForm layout="vertical">
        <AFormItem :label="$t('chatModeration.members.muteModal.duration')">
          <AInputNumber
            v-model="muteHours"
            :min="1"
            :precision="0"
            style="width: 100%"
          />
        </AFormItem>
      </AForm>
    </AModal>

    <AModal
      :visible="blockModalVisible"
      :title="blockModalTitle"
      :confirm-loading="loading.block"
      destroy-on-close
      @ok="submitBlock"
      @cancel="closeBlockModal"
    >
      <AForm layout="vertical">
        <AFormItem :label="$t('chatModeration.members.blockModal.blocker')">
          <AInput v-model="blockForm.blockerId" />
        </AFormItem>
        <AFormItem :label="$t('chatModeration.members.blockModal.blocked')">
          <AInput v-model="blockForm.blockedId" />
        </AFormItem>
      </AForm>
    </AModal>

    <AModal
      :visible="reportModalVisible"
      :title="$t('chatModeration.reports.resolveModal.title')"
      :confirm-loading="loading.resolveReport"
      destroy-on-close
      @ok="submitResolveReport"
      @cancel="closeReportModal"
    >
      <AForm layout="vertical">
        <AFormItem :label="$t('chatModeration.reports.resolveModal.status')">
          <ASelect v-model="reportStatus">
            <ASelectOption value="RESOLVED">
              {{ $t('chatModeration.status.resolved') }}
            </ASelectOption>
            <ASelectOption value="REJECTED">
              {{ $t('chatModeration.status.rejected') }}
            </ASelectOption>
          </ASelect>
        </AFormItem>
        <AFormItem
          :label="$t('chatModeration.reports.resolveModal.resolution')"
        >
          <ATextarea v-model="reportResolution" :rows="4" />
        </AFormItem>
        <AFormItem :label="$t('chatModeration.reports.resolveModal.notify')">
          <ASwitch v-model="reportNotify" />
        </AFormItem>
        <AFormItem
          v-if="reportNotify"
          :label="$t('chatModeration.reports.resolveModal.channel')"
        >
          <ASelect v-model="reportNotificationChannel">
            <ASelectOption
              v-for="option in notificationChannelOptions"
              :key="option"
              :value="option"
            >
              {{ $t('chatModeration.reports.channels.' + option) }}
            </ASelectOption>
          </ASelect>
        </AFormItem>
        <AFormItem
          v-if="reportNotify"
          :label="$t('chatModeration.reports.resolveModal.message')"
        >
          <ATextarea
            v-model="reportNotificationMessage"
            :rows="3"
            :max-length="500"
            show-count
            :placeholder="
              $t(
                'chatModeration.reports.resolveModal.messagePlaceholder'
              ).toString()
            "
          />
        </AFormItem>
      </AForm>
    </AModal>
  </div>
</template>

<script lang="ts">
  import {
    AnomalyParams,
    blockUser,
    ChatStatistics,
    ConversationListParams,
    ConversationListResponse,
    ConversationMember,
    ConversationSummary,
    fetchAnomalousMessages,
    fetchConversationMembers,
    fetchConversationMessages,
    fetchConversationOverview,
    fetchConversations,
    fetchDailyTrend,
    fetchReports,
    fetchReportTypeStats,
    fetchStatistics,
    fetchWeeklyTrend,
    kickMember,
    MemberListParams,
    MessageItem,
    MessageListParams,
    muteMember,
    PagedResult,
    ReportItem,
    ReportListParams,
    ReportTypeStats,
    resolveReport,
    ResolveReportPayload,
    TrendData,
    TrendParams,
    unblockUser,
    unmuteMember,
  } from '@/api/ChatAdmin';
  import { Component, Vue } from 'vue-property-decorator';
  import moment, { Moment } from 'moment';

  interface ConversationFilters {
    keyword?: string;
    type?: string;
    dateRange: Moment[];
  }

  interface MessageFilters {
    senderId?: number | null;
    messageType?: string | null;
    search?: string;
    dateRange: Moment[];
  }

  interface ReportFilters {
    status?: string | null;
    reporterId?: number | null;
    accusedUserId?: number | null;
    messageId?: number | null;
    search?: string;
    dateRange: Moment[];
  }

  interface MemberFilters {
    userId?: number | null;
    role?: string | null;
    muteStatus?: string | null;
  }

  interface PaginationState {
    current: number;
    pageSize: number;
    total: number;
  }

  @Component
  export default class ChatModeration extends Vue {
    private conversationList: ConversationSummary[] = [];
    private conversationOverview: Partial<ConversationSummary> | null = null;
    private conversationFilters: ConversationFilters = {
      keyword: undefined,
      type: undefined,
      dateRange: [],
    };
    private conversationPagination: PaginationState = {
      current: 1,
      pageSize: 20,
      total: 0,
    };

    private selectedConversationId: number | null = null;
    private activeTab: string = 'statistics';

    private statistics: ChatStatistics = {
      activeConversations: 0,
      totalConversations: 0,
      todayMessages: 0,
      weeklyMessages: 0,
      monthlyMessages: 0,
      reportResolutionRate: 0,
      pendingReports: 0,
      resolvedReports: 0,
      blockedUsers: 0,
      mutedMembers: 0,
    };

    private trendData: TrendData[] = [];
    private trendType: string = 'daily';
    private trendDateRange: Moment[] = [];

    private reportTypeStats: ReportTypeStats[] = [];

    private anomalyList: MessageItem[] = [];
    private anomalyThreshold: number = 50;
    private anomalyTimeWindow: number = 60;

    private messageList: MessageItem[] = [];
    private messageFilters: MessageFilters = {
      senderId: undefined,
      messageType: undefined,
      search: undefined,
      dateRange: [],
    };
    private messagePagination: PaginationState = {
      current: 1,
      pageSize: 20,
      total: 0,
    };

    private memberList: ConversationMember[] = [];
    private memberFilters: MemberFilters = {
      userId: undefined,
      role: undefined,
      muteStatus: undefined,
    };

    private reportList: ReportItem[] = [];
    private reportFilters: ReportFilters = {
      status: undefined,
      reporterId: undefined,
      accusedUserId: undefined,
      messageId: undefined,
      search: undefined,
      dateRange: [],
    };
    private reportPagination: PaginationState = {
      current: 1,
      pageSize: 20,
      total: 0,
    };

    private loading = {
      conversations: false,
      overview: false,
      messages: false,
      members: false,
      reports: false,
      mute: false,
      block: false,
      resolveReport: false,
    };

    private muteModalVisible = false;
    private muteTarget: ConversationMember | null = null;
    private muteHours = 24;

    private blockModalVisible = false;
    private blockModalMode: 'block' | 'unblock' = 'block';
    private blockTarget: ConversationMember | null = null;
    private blockForm = {
      blockerId: '',
      blockedId: '',
    };

    private reportModalVisible = false;
    private reportTarget: ReportItem | null = null;
    private reportStatus: string = 'RESOLVED';
    private reportResolution: string = '';
    private reportNotify: boolean = false;
    private reportNotificationChannel: string = 'ADMIN_MANUAL';
    private reportNotificationMessage: string = '';
    private readonly notificationChannelOptions: string[] = [
      'ADMIN_MANUAL',
      'SYSTEM_MESSAGE',
      'EMAIL',
    ];

    private refreshInterval: number | null = null;
    private autoRefreshEnabled: boolean = false;
    private readonly REFRESH_INTERVAL_MS = 10000; // 10 seconds

    created() {
      this.loadConversations();
      this.loadStatistics();
      this.startAutoRefresh();
    }

    beforeDestroy() {
      this.stopAutoRefresh();
    }

    private startAutoRefresh() {
      if (this.refreshInterval) {
        return;
      }
      this.autoRefreshEnabled = true;
      this.refreshInterval = window.setInterval(() => {
        if (!this.autoRefreshEnabled || !this.selectedConversationId) {
          return;
        }
        if (this.activeTab === 'members') {
          this.loadMembers();
        } else if (this.activeTab === 'reports') {
          this.loadReports();
        }
      }, this.REFRESH_INTERVAL_MS);
    }

    private stopAutoRefresh() {
      if (this.refreshInterval) {
        clearInterval(this.refreshInterval);
        this.refreshInterval = null;
      }
      this.autoRefreshEnabled = false;
    }

    get detailTitle(): string {
      const conversation = this.conversationList.find(
        item => item.conversationId === this.selectedConversationId
      );
      if (conversation && conversation.title) {
        return conversation.title;
      }
      if (this.selectedConversationId != null) {
        return `#${this.selectedConversationId}`;
      }
      return '';
    }

    get conversationColumns() {
      return [
        {
          title: this.$t(
            'chatModeration.conversations.columns.conversationId'
          ).toString(),
          dataIndex: 'conversationId',
          key: 'conversationId',
          width: 110,
        },
        {
          title: this.$t(
            'chatModeration.conversations.columns.title'
          ).toString(),
          dataIndex: 'title',
          key: 'title',
        },
        {
          title: this.$t(
            'chatModeration.conversations.columns.type'
          ).toString(),
          dataIndex: 'type',
          key: 'type',
          width: 90,
        },
        {
          title: this.$t(
            'chatModeration.conversations.columns.participants'
          ).toString(),
          dataIndex: 'participantCount',
          key: 'participantCount',
          width: 90,
        },
        {
          title: this.$t(
            'chatModeration.conversations.columns.unread'
          ).toString(),
          dataIndex: 'unreadCount',
          key: 'unreadCount',
          width: 90,
        },
        {
          title: this.$t(
            'chatModeration.conversations.columns.updatedAt'
          ).toString(),
          dataIndex: 'updatedAt',
          key: 'updatedAt',
          width: 120,
          customRender: (text: string) => this.formatDateTime(text),
        },
      ];
    }

    get messageColumns() {
      return [
        {
          title: this.$t('chatModeration.messages.columns.id').toString(),
          dataIndex: 'id',
          key: 'id',
          width: 100,
        },
        {
          title: this.$t('chatModeration.messages.columns.senderId').toString(),
          dataIndex: 'senderId',
          key: 'senderId',
          width: 110,
        },
        {
          title: this.$t('chatModeration.messages.columns.type').toString(),
          dataIndex: 'messageType',
          key: 'messageType',
          width: 90,
        },
        {
          title: this.$t('chatModeration.messages.columns.content').toString(),
          dataIndex: 'content',
          key: 'content',
          scopedSlots: { customRender: 'content' },
        },
        {
          title: this.$t('chatModeration.messages.columns.media').toString(),
          dataIndex: 'mediaUri',
          key: 'mediaUri',
          width: 160,
          scopedSlots: { customRender: 'media' },
        },
        {
          title: this.$t(
            'chatModeration.messages.columns.delivered'
          ).toString(),
          dataIndex: 'deliveredCount',
          key: 'deliveredCount',
          width: 90,
        },
        {
          title: this.$t('chatModeration.messages.columns.read').toString(),
          dataIndex: 'readCount',
          key: 'readCount',
          width: 90,
        },
        {
          title: this.$t('chatModeration.messages.columns.audience').toString(),
          dataIndex: 'audienceCount',
          key: 'audienceCount',
          width: 90,
        },
        {
          title: this.$t(
            'chatModeration.messages.columns.createdAt'
          ).toString(),
          dataIndex: 'createdAt',
          key: 'createdAt',
          width: 160,
          scopedSlots: { customRender: 'createdAt' },
        },
      ];
    }

    get memberColumns() {
      return [
        {
          title: this.$t('chatModeration.members.columns.userId').toString(),
          dataIndex: 'userId',
          key: 'userId',
          width: 110,
        },
        {
          title: this.$t('chatModeration.members.columns.role').toString(),
          dataIndex: 'role',
          key: 'role',
          width: 90,
          scopedSlots: { customRender: 'role' },
        },
        {
          title: this.$t('chatModeration.members.columns.joinedAt').toString(),
          dataIndex: 'joinedAt',
          key: 'joinedAt',
          width: 160,
          scopedSlots: { customRender: 'joinedAt' },
        },
        {
          title: this.$t(
            'chatModeration.members.columns.mutedUntil'
          ).toString(),
          dataIndex: 'mutedUntil',
          key: 'mutedUntil',
          width: 160,
          scopedSlots: { customRender: 'mutedUntil' },
        },
        {
          title: this.$t('chatModeration.members.columns.lastRead').toString(),
          dataIndex: 'lastReadMessageId',
          key: 'lastReadMessageId',
          width: 140,
        },
        {
          title: this.$t('chatModeration.members.columns.actions').toString(),
          key: 'actions',
          align: 'center',
          fixed: 'right',
          scopedSlots: { customRender: 'actions' },
          width: 280,
        },
      ];
    }

    get reportColumns() {
      return [
        {
          title: this.$t('chatModeration.reports.columns.id').toString(),
          dataIndex: 'id',
          key: 'id',
          width: 100,
        },
        {
          title: this.$t(
            'chatModeration.reports.columns.conversationId'
          ).toString(),
          dataIndex: 'conversationId',
          key: 'conversationId',
          width: 110,
        },
        {
          title: this.$t('chatModeration.reports.columns.messageId').toString(),
          dataIndex: 'messageId',
          key: 'messageId',
          width: 110,
        },
        {
          title: this.$t(
            'chatModeration.reports.columns.reporterId'
          ).toString(),
          dataIndex: 'reporterId',
          key: 'reporterId',
          width: 110,
        },
        {
          title: this.$t(
            'chatModeration.reports.columns.accusedUserId'
          ).toString(),
          dataIndex: 'accusedUserId',
          key: 'accusedUserId',
          width: 110,
        },
        {
          title: this.$t('chatModeration.reports.columns.reason').toString(),
          dataIndex: 'reason',
          key: 'reason',
        },
        {
          title: this.$t('chatModeration.reports.columns.status').toString(),
          dataIndex: 'status',
          key: 'status',
          width: 100,
        },
        {
          title: this.$t('chatModeration.reports.columns.createdAt').toString(),
          dataIndex: 'createdAt',
          key: 'createdAt',
          width: 140,
          scopedSlots: { customRender: 'createdAt' },
        },
        {
          title: this.$t('chatModeration.reports.columns.handledAt').toString(),
          dataIndex: 'handledAt',
          key: 'handledAt',
          width: 140,
          scopedSlots: { customRender: 'handledAt' },
        },
        {
          title: this.$t(
            'chatModeration.reports.columns.notificationChannel'
          ).toString(),
          dataIndex: 'notificationChannel',
          key: 'notificationChannel',
          width: 140,
          scopedSlots: { customRender: 'notificationChannel' },
        },
        {
          title: this.$t(
            'chatModeration.reports.columns.notifiedAt'
          ).toString(),
          dataIndex: 'notifiedAt',
          key: 'notifiedAt',
          width: 140,
          scopedSlots: { customRender: 'notifiedAt' },
        },
        {
          title: this.$t(
            'chatModeration.reports.columns.notificationMessage'
          ).toString(),
          dataIndex: 'notificationMessage',
          key: 'notificationMessage',
          scopedSlots: { customRender: 'notificationMessage' },
        },
        {
          title: this.$t('chatModeration.reports.columns.actions').toString(),
          key: 'actions',
          scopedSlots: { customRender: 'actions' },
          width: 160,
        },
      ];
    }

    get conversationPaginationConfig() {
      return {
        ...this.conversationPagination,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '50', '100'],
        showTotal: (total: number) => `Total ${total}`,
      };
    }

    get messagePaginationConfig() {
      return {
        ...this.messagePagination,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '50', '100'],
        showTotal: (total: number) => `Total ${total}`,
      };
    }

    get reportPaginationConfig() {
      return {
        ...this.reportPagination,
        showSizeChanger: true,
        pageSizeOptions: ['10', '20', '50', '100'],
        showTotal: (total: number) => `Total ${total}`,
      };
    }

    get blockModalTitle(): string {
      const base =
        this.blockModalMode === 'block'
          ? this.$t('chatModeration.members.actions.block').toString()
          : this.$t('chatModeration.members.actions.unblock').toString();
      const targetId =
        this.blockTarget && this.blockTarget.userId
          ? String(this.blockTarget.userId)
          : '';
      return targetId ? `${base} - ${targetId}` : base;
    }

    private conversationRowEvents(record: ConversationSummary) {
      return {
        on: {
          click: () => this.handleConversationSelect(record),
        },
      };
    }

    private conversationRowClass(record: ConversationSummary) {
      return record.conversationId === this.selectedConversationId
        ? 'is-active-row'
        : '';
    }

    private async loadConversations(page?: number) {
      this.loading.conversations = true;
      try {
        if (page) {
          this.conversationPagination.current = page;
        }
        const params: ConversationListParams = {
          pageNo: this.conversationPagination.current,
          pageSize: this.conversationPagination.pageSize,
          keyword: this.conversationFilters.keyword || undefined,
          type: this.conversationFilters.type || undefined,
        };
        if (
          this.conversationFilters.dateRange &&
          this.conversationFilters.dateRange.length === 2
        ) {
          params.startDate = this.conversationFilters.dateRange[0].format(
            'YYYY-MM-DD'
          );
          params.endDate = this.conversationFilters.dateRange[1].format(
            'YYYY-MM-DD'
          );
        }

        const res: ConversationListResponse = await fetchConversations(params);
        this.conversationList = res.list || [];
        this.conversationPagination.total = res.total || 0;
      } catch (error) {
        this.$message.error((error as Error).message || 'Load failed');
      } finally {
        this.loading.conversations = false;
      }
    }

    private async handleConversationSelect(record: ConversationSummary) {
      if (this.selectedConversationId === record.conversationId) {
        return;
      }
      this.selectedConversationId = record.conversationId;
      this.conversationOverview = null;
      this.activeTab = 'messages';
      await this.loadConversationOverview();
      this.messagePagination.current = 1;
      this.reportPagination.current = 1;
      this.loadMessages(true);
      this.loadMembers();
      this.loadReports(true);
    }

    private async loadConversationOverview() {
      if (!this.selectedConversationId) {
        return;
      }
      this.loading.overview = true;
      try {
        const overview = await fetchConversationOverview(
          this.selectedConversationId
        );
        this.conversationOverview = overview || null;
      } catch (error) {
        this.$message.error((error as Error).message || 'Load overview failed');
      } finally {
        this.loading.overview = false;
      }
    }

    private async loadMessages(resetPage = false) {
      if (!this.selectedConversationId) {
        return;
      }
      if (resetPage) {
        this.messagePagination.current = 1;
      }
      this.loading.messages = true;
      try {
        const params: MessageListParams = {
          pageNo: this.messagePagination.current,
          pageSize: this.messagePagination.pageSize,
          senderId: this.messageFilters.senderId || undefined,
          messageType: this.messageFilters.messageType || undefined,
          search: this.messageFilters.search || undefined,
        };
        if (
          this.messageFilters.dateRange &&
          this.messageFilters.dateRange.length === 2
        ) {
          params.startTime = this.messageFilters.dateRange[0].valueOf();
          params.endTime = this.messageFilters.dateRange[1].valueOf();
        }
        const res: PagedResult<MessageItem> = await fetchConversationMessages(
          this.selectedConversationId,
          params
        );
        this.messageList = res.list || [];
        this.messagePagination.total = res.total || 0;
        this.messagePagination.pageSize =
          params.pageSize || this.messagePagination.pageSize;
      } catch (error) {
        this.$message.error((error as Error).message || 'Load messages failed');
      } finally {
        this.loading.messages = false;
      }
    }

    private async loadMembers() {
      if (!this.selectedConversationId) {
        return;
      }
      this.loading.members = true;
      try {
        const params: MemberListParams = {
          userId: this.memberFilters.userId || undefined,
          role: this.memberFilters.role || undefined,
          muteStatus: this.memberFilters.muteStatus || undefined,
        };
        const members = await fetchConversationMembers(
          this.selectedConversationId,
          params
        );
        this.memberList = members || [];
      } catch (error) {
        this.$message.error((error as Error).message || 'Load members failed');
      } finally {
        this.loading.members = false;
      }
    }

    private async loadReports(resetPage = false) {
      if (!this.selectedConversationId) {
        return;
      }
      if (resetPage) {
        this.reportPagination.current = 1;
      }
      this.loading.reports = true;
      try {
        const params: ReportListParams = {
          pageNo: this.reportPagination.current,
          pageSize: this.reportPagination.pageSize,
          status: this.reportFilters.status || undefined,
          reporterId: this.reportFilters.reporterId || undefined,
          accusedUserId: this.reportFilters.accusedUserId || undefined,
          messageId: this.reportFilters.messageId || undefined,
          search: this.reportFilters.search || undefined,
          conversationId: this.selectedConversationId,
        };
        if (
          this.reportFilters.dateRange &&
          this.reportFilters.dateRange.length === 2
        ) {
          params.startTime = this.reportFilters.dateRange[0].valueOf();
          params.endTime = this.reportFilters.dateRange[1].valueOf();
        }
        const res: PagedResult<ReportItem> = await fetchReports(params);
        this.reportList = res.list || [];
        this.reportPagination.total = res.total || 0;
        this.reportPagination.pageSize =
          params.pageSize || this.reportPagination.pageSize;
      } catch (error) {
        this.$message.error((error as Error).message || 'Load reports failed');
      } finally {
        this.loading.reports = false;
      }
    }

    private handleConversationSearch() {
      this.loadConversations(1);
    }

    private handleConversationReset() {
      this.conversationFilters = {
        keyword: undefined,
        type: undefined,
        dateRange: [],
      };
      this.loadConversations(1);
    }

    private handleConversationTableChange(pagination: any) {
      this.conversationPagination.current = pagination.current || 1;
      this.conversationPagination.pageSize =
        pagination.pageSize || this.conversationPagination.pageSize;
      this.loadConversations();
    }

    private handleMessageSearch() {
      this.loadMessages(true);
    }

    private handleMessageReset() {
      this.messageFilters = {
        senderId: undefined,
        messageType: undefined,
        search: undefined,
        dateRange: [],
      };
      this.loadMessages(true);
    }

    private handleMessageTableChange(pagination: any) {
      this.messagePagination.current = pagination.current || 1;
      this.messagePagination.pageSize =
        pagination.pageSize || this.messagePagination.pageSize;
      this.loadMessages();
    }

    private handleMemberSearch() {
      this.loadMembers();
    }

    private handleMemberReset() {
      this.memberFilters = {
        userId: undefined,
        role: undefined,
        muteStatus: undefined,
      };
      this.loadMembers();
    }

    private handleReportSearch() {
      this.loadReports(true);
    }

    private handleReportReset() {
      this.reportFilters = {
        status: undefined,
        reporterId: undefined,
        accusedUserId: undefined,
        messageId: undefined,
        search: undefined,
        dateRange: [],
      };
      this.loadReports(true);
    }

    private handleReportTableChange(pagination: any) {
      this.reportPagination.current = pagination.current || 1;
      this.reportPagination.pageSize =
        pagination.pageSize || this.reportPagination.pageSize;
      this.loadReports();
    }

    private handleTabChange(key: string) {
      this.activeTab = key;
      if (key === 'statistics') {
        this.loadStatistics();
        this.loadTrend();
        this.loadReportTypeStats();
        this.loadAnomalies();
      } else if (!this.selectedConversationId) {
      } else if (key === 'messages') {
        this.loadMessages();
      } else if (key === 'members') {
        this.loadMembers();
      } else if (key === 'reports') {
        this.loadReports();
      }
    }

    private async loadStatistics() {
      this.loading.statistics = true;
      try {
        const stats = await fetchStatistics();
        this.statistics = stats;
      } catch (error) {
        this.$message.error(
          (error as Error).message || 'Load statistics failed'
        );
      } finally {
        this.loading.statistics = false;
      }
    }

    private async loadTrend() {
      this.loading.trend = true;
      try {
        const params: TrendParams = {};
        if (this.trendDateRange && this.trendDateRange.length === 2) {
          params.startDate = this.trendDateRange[0].format('YYYY-MM-DD');
          params.endDate = this.trendDateRange[1].format('YYYY-MM-DD');
        }
        const data =
          this.trendType === 'daily'
            ? await fetchDailyTrend(params)
            : await fetchWeeklyTrend(params);
        this.trendData = data || [];
        this.renderTrendChart();
      } catch (error) {
        this.$message.error((error as Error).message || 'Load trend failed');
      } finally {
        this.loading.trend = false;
      }
    }

    private async loadReportTypeStats() {
      try {
        const params: TrendParams = {};
        if (this.trendDateRange && this.trendDateRange.length === 2) {
          params.startDate = this.trendDateRange[0].format('YYYY-MM-DD');
          params.endDate = this.trendDateRange[1].format('YYYY-MM-DD');
        }
        const stats = await fetchReportTypeStats(params);
        this.reportTypeStats = stats || [];
        this.renderReportTypeChart();
      } catch (error) {
        this.$message.error(
          (error as Error).message || 'Load report type stats failed'
        );
      }
    }

    private async loadAnomalies() {
      this.loading.anomalies = true;
      try {
        const params: AnomalyParams = {
          threshold: this.anomalyThreshold,
          timeWindowMinutes: this.anomalyTimeWindow,
        };
        const anomalies = await fetchAnomalousMessages(params);
        this.anomalyList = anomalies || [];
      } catch (error) {
        this.$message.error(
          (error as Error).message || 'Load anomalies failed'
        );
      } finally {
        this.loading.anomalies = false;
      }
    }

    private handleTrendDateChange() {
      // Date range changed, will reload on next loadTrend call
    }

    get anomalyColumns() {
      return [
        {
          title: this.$t('chatModeration.messages.columns.senderId').toString(),
          dataIndex: 'senderId',
          key: 'senderId',
          width: 100,
        },
        {
          title: this.$t(
            'chatModeration.messages.columns.conversationId'
          ).toString(),
          dataIndex: 'conversationId',
          key: 'conversationId',
          width: 120,
        },
        {
          title: this.$t(
            'chatModeration.messages.columns.messageType'
          ).toString(),
          dataIndex: 'messageType',
          key: 'messageType',
          width: 100,
        },
        {
          title: this.$t('chatModeration.messages.columns.content').toString(),
          dataIndex: 'content',
          key: 'content',
          ellipsis: true,
        },
        {
          title: this.$t(
            'chatModeration.messages.columns.createdAt'
          ).toString(),
          dataIndex: 'createdAt',
          key: 'createdAt',
          width: 160,
          scopedSlots: { customRender: 'createdAt' },
        },
      ];
    }

    private renderTrendChart() {
      // TODO: Implement chart rendering using ECharts or other chart library
      // For now, just a placeholder
      const chartContainer = document.getElementById('messageTrendChart');
      if (chartContainer && this.trendData.length > 0) {
        // Chart rendering logic here
      }
    }

    private renderReportTypeChart() {
      // TODO: Implement chart rendering using ECharts or other chart library
      // For now, just a placeholder
      const chartContainer = document.getElementById('reportTypeChart');
      if (chartContainer && this.reportTypeStats.length > 0) {
        // Chart rendering logic here
      }
    }

    private formatDateTime(value?: string | number | Date | null): string {
      if (!value) {
        return '';
      }
      return moment(value).format('YYYY-MM-DD HH:mm:ss');
    }

    private formatChannel(channel?: string | null): string {
      if (!channel) {
        return '-';
      }
      const key = `chatModeration.reports.channels.${channel}`;
      const translated = this.$t(key);
      const text = translated != null ? translated.toString() : '';
      return text && text !== key ? text : channel;
    }

    private isMemberMuted(member: ConversationMember): boolean {
      if (!member.mutedUntil) {
        return false;
      }
      const mutedUntil = moment(member.mutedUntil);
      return mutedUntil.isAfter(moment());
    }

    private resetReportModalExtras() {
      this.reportNotify = false;
      this.reportNotificationChannel = 'ADMIN_MANUAL';
      this.reportNotificationMessage = '';
    }

    private openMuteModal(member: ConversationMember) {
      this.muteTarget = member;
      this.muteHours = 24;
      this.muteModalVisible = true;
    }

    private async submitMute() {
      if (!this.selectedConversationId || !this.muteTarget) {
        return;
      }
      this.loading.mute = true;
      try {
        const mutedUntil = Date.now() + this.muteHours * 3600 * 1000;
        await muteMember(
          this.selectedConversationId,
          this.muteTarget.userId,
          mutedUntil
        );
        this.$message.success(
          this.$t('chatModeration.members.actions.mute').toString()
        );
        this.muteModalVisible = false;
        this.loadMembers();
      } catch (error) {
        this.$message.error((error as Error).message || 'Mute failed');
      } finally {
        this.loading.mute = false;
      }
    }

    private async handleUnmute(member: ConversationMember) {
      if (!this.selectedConversationId) {
        return;
      }
      this.loading.mute = true;
      try {
        await unmuteMember(this.selectedConversationId, member.userId);
        this.$message.success(
          this.$t('chatModeration.members.actions.unmute').toString()
        );
        this.loadMembers();
      } catch (error) {
        this.$message.error((error as Error).message || 'Unmute failed');
      } finally {
        this.loading.mute = false;
      }
    }

    private closeMuteModal() {
      this.muteModalVisible = false;
      this.muteTarget = null;
      this.muteHours = 24;
    }

    private openBlockModal(
      member: ConversationMember,
      mode: 'block' | 'unblock' = 'block'
    ) {
      this.blockTarget = member;
      this.blockModalMode = mode;
      this.blockForm.blockedId = member.userId ? String(member.userId) : '';
      this.blockForm.blockerId = '';
      this.blockModalVisible = true;
    }

    private async submitBlock() {
      if (!this.blockTarget) {
        return;
      }
      const blockerId = Number(this.blockForm.blockerId);
      const blockedId = Number(
        this.blockForm.blockedId || this.blockTarget.userId
      );
      if (!blockerId || !blockedId) {
        this.$message.warning('Invalid parameters');
        return;
      }
      this.loading.block = true;
      try {
        if (this.blockModalMode === 'block') {
          await blockUser(blockerId, blockedId);
          this.$message.success(
            this.$t('chatModeration.members.actions.block').toString()
          );
        } else {
          await unblockUser(blockerId, blockedId);
          this.$message.success(
            this.$t('chatModeration.members.actions.unblock').toString()
          );
        }
        this.blockModalVisible = false;
        this.resetBlockForm();
        this.blockModalMode = 'block';
        this.blockTarget = null;
        this.loadMembers();
      } catch (error) {
        this.$message.error((error as Error).message || 'Operation failed');
      } finally {
        this.loading.block = false;
      }
    }

    private closeBlockModal() {
      this.blockModalVisible = false;
      this.blockTarget = null;
      this.blockModalMode = 'block';
      this.resetBlockForm();
    }

    private resetBlockForm() {
      this.blockForm.blockerId = '';
      this.blockForm.blockedId = '';
    }

    private async handleKick(member: ConversationMember) {
      if (!this.selectedConversationId) {
        return;
      }
      try {
        await kickMember(this.selectedConversationId, member.userId);
        this.$message.success(
          this.$t('chatModeration.members.actions.kick').toString()
        );
        this.loadMembers();
      } catch (error) {
        this.$message.error((error as Error).message || 'Kick failed');
      }
    }

    private openReportModal(report: ReportItem, status: string) {
      this.reportTarget = report;
      this.reportStatus = status;
      this.reportResolution = report.resolution || '';
      this.resetReportModalExtras();
      if (report.notificationChannel) {
        this.reportNotificationChannel = report.notificationChannel;
      }
      if (report.notificationMessage) {
        this.reportNotify = true;
        this.reportNotificationMessage = report.notificationMessage;
      }
      this.reportModalVisible = true;
    }

    private async submitResolveReport() {
      if (!this.reportTarget) {
        return;
      }

      const payload: ResolveReportPayload = {
        status: this.reportStatus,
        resolution: this.reportResolution || undefined,
      };

      if (this.reportNotify) {
        const trimmed = (this.reportNotificationMessage || '').trim();
        if (!trimmed) {
          this.$message.warning(
            this.$t(
              'chatModeration.reports.resolveModal.messageRequired'
            ).toString()
          );
          return;
        }
        payload.notifyReporter = true;
        payload.notificationChannel = this.reportNotificationChannel;
        payload.notificationMessage = trimmed;
      }

      this.loading.resolveReport = true;
      try {
        await resolveReport(this.reportTarget.id, payload);
        const successKey =
          this.reportStatus === 'REJECTED'
            ? 'chatModeration.reports.toast.rejectSuccess'
            : 'chatModeration.reports.toast.resolveSuccess';
        this.$message.success(this.$t(successKey).toString());
        this.reportModalVisible = false;
        this.reportTarget = null;
        this.resetReportModalExtras();
        this.loadReports();
      } catch (error) {
        this.$message.error((error as Error).message || 'Resolve failed');
      } finally {
        this.loading.resolveReport = false;
      }
    }

    private closeReportModal() {
      this.reportModalVisible = false;
      this.reportTarget = null;
      this.resetReportModalExtras();
    }
  }
</script>

<style lang="less" scoped>
  .chat-moderation {
    .filter-card {
      margin-bottom: 16px;
    }

    .conversation-card {
      height: 100%;
    }

    .detail-card {
      min-height: 520px;
    }

    .overview-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
      grid-gap: 12px;
      margin-bottom: 16px;

      .overview-item {
        background: #fafafa;
        border: 1px solid #f0f0f0;
        border-radius: 4px;
        padding: 10px 12px;
        display: flex;
        flex-direction: column;

        .label {
          font-size: 12px;
          color: #888;
        }

        .value {
          font-size: 14px;
          font-weight: 500;
          margin-top: 4px;
          color: #333;
        }
      }
    }

    .detail-placeholder {
      text-align: center;
      padding: 120px 0;
      color: #999;
    }

    .tab-toolbar {
      margin-bottom: 16px;
    }

    .content-preview {
      display: inline-block;
      max-width: 260px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .is-active-row {
      background-color: #e6f7ff !important;
    }
  }
</style>
