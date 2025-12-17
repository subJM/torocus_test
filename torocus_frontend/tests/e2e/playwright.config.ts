import { defineConfig, devices } from '@playwright/test';

const baseURL = process.env.E2E_BASE_URL ?? 'http://localhost:8060';
const selectedBrowsers = (process.env.E2E_BROWSERS ?? 'firefox')
  .split(',')
  .map((browser) => browser.trim().toLowerCase())
  .filter(Boolean);

const projects = [] as { name: string; use: Record<string, unknown> }[];

if (selectedBrowsers.includes('chromium')) {
  projects.push({
    name: 'chromium',
    use: { ...devices['Desktop Chrome'] },
  });
}

if (selectedBrowsers.includes('firefox')) {
  projects.push({
    name: 'firefox',
    use: { ...devices['Desktop Firefox'] },
  });
}

if (projects.length === 0) {
  projects.push({
    name: 'firefox',
    use: { ...devices['Desktop Firefox'] },
  });
}

export default defineConfig({
  testDir: './specs',
  timeout: 60 * 1000,
  expect: {
    timeout: 5 * 1000,
  },
  retries: process.env.CI ? 1 : 0,
  workers: process.env.CI ? 2 : 1,
  reporter: process.env.CI
    ? [['github'], ['html', { open: 'never', outputFolder: '../../playwright-report' }]]
    : [['list'], ['html', { open: 'never', outputFolder: '../../playwright-report' }]],
  use: {
    baseURL,
    video: 'retain-on-failure',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    viewport: { width: 1440, height: 900 },
    actionTimeout: 15 * 1000,
    navigationTimeout: 30 * 1000,
  },
  projects,
});

