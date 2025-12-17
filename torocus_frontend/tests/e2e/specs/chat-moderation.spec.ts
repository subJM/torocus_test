import { expect, test, request, type Page } from '@playwright/test';
import {
  cleanupChatData,
  fetchBlockRecord,
  fetchReportStatus,
  seedChatData,
  SeedContext,
} from '../utils/db';

const FRONTEND_BASE = process.env.E2E_FRONTEND_BASE ?? 'http://localhost:8060';
const ADMIN_API_BASE = process.env.E2E_ADMIN_API_BASE ?? 'http://localhost:9000';

interface AdminSession {
  sessionId: string;
  nickName?: string;
  type?: number;
}

let seedContext: SeedContext | undefined;
let adminSession: AdminSession | undefined;

async function establishAdminSession(page: Page): Promise<AdminSession> {
  const credentials = {
    account: process.env.E2E_ADMIN_ACCOUNT ?? 'admin',
    password: process.env.E2E_ADMIN_PASSWORD ?? '123456',
  };

  const apiContext = await request.newContext({ baseURL: ADMIN_API_BASE });
  const response = await apiContext.post('/admin/admin/login', { form: credentials });
  expect(response.ok()).toBeTruthy();
  const payload = await response.json();
  expect(payload?.ok ?? false).toBeTruthy();
  const data = payload.data ?? {};
  expect(data.sessionId, 'sessionId from admin login').toBeTruthy();

  await apiContext.dispose();

  const session: AdminSession = {
    sessionId: data.sessionId as string,
    nickName: data.nickName as string | undefined,
    type: data.type as number | undefined,
  };

  await page.addInitScript((sessionInfo) => {
    window.localStorage.clear();
    window.sessionStorage.clear();
    window.localStorage.setItem('sessionId', sessionInfo.sessionId);
    window.localStorage.setItem('userName', sessionInfo.nickName ?? 'Admin');
    window.localStorage.setItem('torocusType', String(sessionInfo.type ?? 1));
    window.localStorage.setItem('t_language', 'zh-cn');
  }, session);

  const doubleAdminPattern = `${ADMIN_API_BASE.replace(/\/$/, '')}/admin/admin/`;
  await page.route(`${doubleAdminPattern}**`, (route) => {
    const newUrl = route.request().url().replace('/admin/admin/', '/admin/');
    route.continue({ url: newUrl });
  });

  await page.goto(`${FRONTEND_BASE}/#/chat/moderation`, { waitUntil: 'domcontentloaded' });
  await expect(page).toHaveURL(/#\/chat\/moderation$/);
  await page.getByRole('textbox', { name: '关键字' }).waitFor({ state: 'visible', timeout: 10_000 });
  const conversationsRequest = page.waitForResponse((res) =>
    res.url().includes('/admin/chat/conversations') && res.request().method() === 'GET'
  );
  await page.getByRole('button', { name: '查询' }).click();
  const conversationsResponse = await conversationsRequest;
  if (!conversationsResponse.ok()) {
    const body = await conversationsResponse.text();
    throw new Error(
      `Failed to load conversations. Url: ${conversationsResponse.url()} Status: ${conversationsResponse.status()} Body: ${body}`
    );
  }
  await page.waitForSelector('.conversation-card .ant-table-row', { timeout: 20_000 });

  adminSession = session;
  return session;
}

async function adminApiContext() {
  if (!adminSession) {
    throw new Error('Admin session not established');
  }
  return request.newContext({
    baseURL: ADMIN_API_BASE,
    extraHTTPHeaders: {
      sessionId: adminSession.sessionId,
      'Content-Type': 'application/json',
    },
  });
}

test.describe.serial('Admin chat moderation console', () => {
  test.beforeAll(async () => {
    seedContext = await seedChatData();
  });

  test.afterAll(async () => {
    await cleanupChatData(seedContext);
  });

  test.beforeEach(async ({ page }) => {
    await establishAdminSession(page);
  });

  test('filters conversations by keyword', async ({ page }) => {
    test.skip(!seedContext, 'Seed data not available');
    const title = seedContext!.primaryConversationTitle;

    await page.getByRole('textbox', { name: '关键字' }).fill(title);
    await page.getByRole('button', { name: '查询' }).click();

    const rows = page.locator('.conversation-card .ant-table-row');
    await expect(rows).toHaveCount(1, { timeout: 10_000 });
    await expect(rows.first()).toContainText(title);
  });

  test('supports pagination across conversation list', async ({ page }) => {
    test.skip(!seedContext, 'Seed data not available');

    const pageTwo = page
      .locator('.ant-pagination-item')
      .filter({ hasText: '2' })
      .first();
    await pageTwo.waitFor({ state: 'visible', timeout: 10_000 });
    await pageTwo.click();

    await expect(page.locator('.ant-pagination-item-active')).toHaveText('2');
    await expect(page.locator('.conversation-card .ant-table-row').first()).toBeVisible();
  });

  test('blocks and unblocks a member from conversation', async ({ page }) => {
    test.skip(!seedContext, 'Seed data not available');
    const { primaryConversationTitle, ownerId, memberId } = seedContext!;

    const apiContext = await adminApiContext();

    const blockResponse = await apiContext.post('/admin/chat/block', {
      data: { blockerId: ownerId, blockedId: memberId },
    });
    expect(blockResponse.ok()).toBeTruthy();
    const blockPayload = await blockResponse.json();
    expect(blockPayload?.ok ?? false).toBeTruthy();

    await expect
      .poll(async () => fetchBlockRecord(ownerId, memberId), {
        timeout: 15_000,
        message: 'Member should become blocked',
      })
      .toBeTruthy();

    const unblockResponse = await apiContext.delete(
      `/admin/chat/block?blockerId=${ownerId}&blockedId=${memberId}`
    );
    expect(unblockResponse.ok()).toBeTruthy();
    const unblockPayload = await unblockResponse.json();
    expect(unblockPayload?.ok ?? false).toBeTruthy();

    await expect
      .poll(async () => fetchBlockRecord(ownerId, memberId), {
        timeout: 15_000,
        message: 'Member should be unblocked',
      })
      .toBeFalsy();

    await apiContext.dispose();

    // Refresh moderation page to ensure UI remains responsive after API actions.
    await page.goto(`${FRONTEND_BASE}/#/chat/moderation`, { waitUntil: 'domcontentloaded' });
    await page.getByRole('textbox', { name: '关键字' }).fill(primaryConversationTitle);
    await page.getByRole('button', { name: '查询' }).click();
    await page.waitForSelector('.conversation-card .ant-table-row', { timeout: 10_000 });
  });

  test('resolves a pending chat report', async ({ page }) => {
    test.skip(!seedContext, 'Seed data not available');
    const { reportId } = seedContext!;
    const resolution = `E2E resolved ${Date.now()}`;

    const apiContext = await adminApiContext();
    const resolveResponse = await apiContext.post(
      `/admin/chat/reports/${reportId}/resolve`,
      { data: { status: 'RESOLVED', resolution } }
    );
    expect(resolveResponse.ok()).toBeTruthy();
    const resolvePayload = await resolveResponse.json();
    expect(resolvePayload?.ok ?? false).toBeTruthy();
    await apiContext.dispose();

    await expect
      .poll(async () => fetchReportStatus(reportId), {
        message: 'Report should be marked as resolved',
        timeout: 15_000,
      })
      .toEqual(expect.objectContaining({ status: 'RESOLVED', resolution }));
  });
});

