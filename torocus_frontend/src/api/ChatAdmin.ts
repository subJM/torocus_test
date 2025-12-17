import { Response } from '@/api/types/Response';
import Request from '@/utils/Request';

const request = new Request();

export interface ConversationListParams {
  pageNo?: number;
  pageSize?: number;
  keyword?: string;
  type?: string;
  startDate?: string;
  endDate?: string;
}

export interface ConversationSummary {
  conversationId: number;
  type: string;
  title: string;
  avatarUrl?: string;
  createdBy?: number;
  createdAt?: string;
  updatedAt?: string;
  participantCount?: number;
  unreadCount?: number;
  totalMessageCount?: number;
  lastMessageId?: number;
  lastMessageSenderId?: number;
  lastMessageType?: string;
  lastMessagePreview?: string;
  lastMessageAt?: string;
}

export interface ConversationListResponse {
  total: number;
  pageSize: number;
  totalPage: number;
  list: ConversationSummary[];
}

export interface ConversationMember {
  conversationId: number;
  userId: number;
  role?: string;
  joinedAt?: string;
  mutedUntil?: string;
  lastReadMessageId?: number;
}

export interface MessageItem {
  id: number;
  conversationId: number;
  senderId: number;
  messageType: string;
  content?: string;
  mediaUri?: string;
  createdAt?: string;
  deliveredCount?: number;
  readCount?: number;
  audienceCount?: number;
}

export interface ReportItem {
  id: number;
  conversationId: number;
  messageId: number;
  reporterId: number;
  accusedUserId?: number;
  reason?: string;
  evidence?: string;
  status: string;
  createdAt?: string;
  handledAt?: string;
  handledBy?: number;
  resolution?: string;
  notifiedAt?: string;
  notificationChannel?: string;
  notificationMessage?: string;
}

export interface ResolveReportPayload {
  status: string;
  resolution?: string;
  notifyReporter?: boolean;
  notificationChannel?: string;
  notificationMessage?: string;
}

function unwrap<T>(res: Response<T>): T {
  if (((res.code as unknown) as number) === 200 || res.code === '200') {
    return res.data;
  }
  throw new Error(res.msg || 'Request failed');
}

export async function fetchConversations(
  params: ConversationListParams
): Promise<ConversationListResponse> {
  const res = await request.createAPI('chat/conversations', 'GET', params);
  return unwrap(res.data || res);
}

export async function fetchConversationOverview(conversationId: number) {
  const res = await request.createAPI(
    `chat/conversations/${conversationId}/overview`,
    'GET'
  );
  return unwrap(res.data || res);
}

export interface MemberListParams {
  userId?: number;
  role?: string;
  muteStatus?: string;
}

export async function fetchConversationMembers(
  conversationId: number,
  params?: MemberListParams
): Promise<ConversationMember[]> {
  const res = await request.createAPI(
    `chat/conversations/${conversationId}/members`,
    'GET',
    params
  );
  return unwrap(res.data || res);
}

export interface MessageListParams {
  pageNo?: number;
  pageSize?: number;
  senderId?: number;
  messageType?: string;
  search?: string;
  startTime?: number;
  endTime?: number;
}

export interface PagedResult<T> {
  total: number;
  pageSize: number;
  totalPage: number;
  list: T[];
}

export async function fetchConversationMessages(
  conversationId: number,
  params: MessageListParams
): Promise<PagedResult<MessageItem>> {
  const res = await request.createAPI(
    `chat/conversations/${conversationId}/messages`,
    'GET',
    params
  );
  return unwrap(res.data || res);
}

export interface ReportListParams {
  pageNo?: number;
  pageSize?: number;
  status?: string;
  reporterId?: number;
  accusedUserId?: number;
  conversationId?: number;
  messageId?: number;
  search?: string;
  startTime?: number;
  endTime?: number;
}

export async function fetchReports(
  params: ReportListParams
): Promise<PagedResult<ReportItem>> {
  const res = await request.createAPI('chat/reports', 'GET', params);
  return unwrap(res.data || res);
}

export async function resolveReport(
  reportId: number,
  payload: ResolveReportPayload
) {
  const res = await request.createAPI(
    `chat/reports/${reportId}/resolve`,
    'POST',
    payload
  );
  return unwrap(res.data || res);
}

export async function kickMember(conversationId: number, userId: number) {
  const res = await request.createAPI(
    `chat/conversations/${conversationId}/members/${userId}/kick`,
    'POST',
    {}
  );
  return unwrap(res.data || res);
}

export async function muteMember(
  conversationId: number,
  userId: number,
  mutedUntil: number
) {
  const res = await request.createAPI(
    `chat/conversations/${conversationId}/members/${userId}/mute`,
    'POST',
    { mutedUntil }
  );
  return unwrap(res.data || res);
}

export async function unmuteMember(conversationId: number, userId: number) {
  const res = await request.createAPI(
    `chat/conversations/${conversationId}/members/${userId}/mute`,
    'DELETE'
  );
  return unwrap(res.data || res);
}

export async function blockUser(blockerId: number, blockedId: number) {
  const res = await request.createAPI('chat/block', 'POST', {
    blockerId,
    blockedId,
  });
  return unwrap(res.data || res);
}

export async function unblockUser(blockerId: number, blockedId: number) {
  const res = await request.createAPI('chat/block', 'DELETE', {
    blockerId,
    blockedId,
  });
  return unwrap(res.data || res);
}

export interface ChatStatistics {
  activeConversations: number;
  totalConversations: number;
  todayMessages: number;
  weeklyMessages: number;
  monthlyMessages: number;
  reportResolutionRate: number;
  pendingReports: number;
  resolvedReports: number;
  blockedUsers: number;
  mutedMembers: number;
}

export interface TrendData {
  date: string;
  messageCount: number;
  conversationCount: number;
  reportCount: number;
  resolvedReportCount: number;
}

export interface ReportTypeStats {
  reason: string;
  count: number;
  resolvedCount: number;
  resolutionRate: number;
}

export async function fetchStatistics(): Promise<ChatStatistics> {
  const res = await request.createAPI('chat/statistics', 'GET');
  return unwrap(res.data || res);
}

export interface TrendParams {
  startDate?: string;
  endDate?: string;
}

export async function fetchDailyTrend(
  params?: TrendParams
): Promise<TrendData[]> {
  const res = await request.createAPI(
    'chat/statistics/trend/daily',
    'GET',
    params
  );
  return unwrap(res.data || res);
}

export async function fetchWeeklyTrend(
  params?: TrendParams
): Promise<TrendData[]> {
  const res = await request.createAPI(
    'chat/statistics/trend/weekly',
    'GET',
    params
  );
  return unwrap(res.data || res);
}

export async function fetchReportTypeStats(
  params?: TrendParams
): Promise<ReportTypeStats[]> {
  const res = await request.createAPI(
    'chat/statistics/reports/by-type',
    'GET',
    params
  );
  return unwrap(res.data || res);
}

export interface AnomalyParams {
  threshold?: number;
  timeWindowMinutes?: number;
}

export async function fetchAnomalousMessages(
  params?: AnomalyParams
): Promise<MessageItem[]> {
  const res = await request.createAPI(
    'chat/statistics/anomalies',
    'GET',
    params
  );
  return unwrap(res.data || res);
}
