import mysql, { Connection, ResultSetHeader, RowDataPacket } from 'mysql2/promise';

const DEFAULT_PASSWORD_HASH = process.env.E2E_USER_PASSWORD_HASH ?? 'NkL34JGlJYR4Oin2PzkN6A==';

const dbConfig = {
  host: process.env.E2E_DB_HOST ?? '::1',
  port: Number.parseInt(process.env.E2E_DB_PORT ?? '3306', 10),
  user: process.env.E2E_DB_USER ?? 'e2e',
  password: process.env.E2E_DB_PASSWORD ?? 'torocus_e2e',
  database: process.env.E2E_DB_NAME ?? 'torocus',
};

export interface SeedContext {
  scenario: string;
  ownerId: number;
  memberId: number;
  conversationIds: number[];
  conversationTitles: string[];
  primaryConversationId: number;
  primaryConversationTitle: string;
  primaryMessageIds: number[];
  reportId: number;
}

async function withConnection<T>(handler: (connection: Connection) => Promise<T>): Promise<T> {
  const connection = await mysql.createConnection(dbConfig);
  try {
    return await handler(connection);
  } finally {
    await connection.end();
  }
}

async function ensureUser(
  connection: Connection,
  params: { phone: string; nickname: string; email?: string }
): Promise<number> {
  const { phone, nickname, email } = params;
  const [existing] = await connection.execute<RowDataPacket[]>(
    'SELECT id FROM user WHERE phone = ? LIMIT 1',
    [phone]
  );
  if (existing.length > 0) {
    return Number(existing[0].id);
  }

  const [result] = await connection.execute<ResultSetHeader>(
    `INSERT INTO user (nickname, phone, password, status, email, created, modifyed)
     VALUES (?, ?, ?, 1, ?, NOW(), NOW())`,
    [nickname, phone, DEFAULT_PASSWORD_HASH, email ?? null]
  );
  return Number(result.insertId);
}

function conversationTitle(scenario: string, index: number) {
  return `${scenario} Room ${String(index + 1).padStart(2, '0')}`;
}

export async function seedChatData(): Promise<SeedContext> {
  const scenario = `E2E Moderation ${Date.now()}`;
  return withConnection(async (connection) => {
    await connection.beginTransaction();
    try {
      const ownerId = await ensureUser(connection, {
        phone: '13800138100',
        nickname: `${scenario} Owner`,
        email: `${Date.now()}-owner@example.com`,
      });
      const memberId = await ensureUser(connection, {
        phone: '13800138101',
        nickname: `${scenario} Member`,
        email: `${Date.now()}-member@example.com`,
      });

      const conversationIds: number[] = [];
      const conversationTitles: string[] = [];
      const primaryMessageIds: number[] = [];
      const now = Date.now();
      const totalConversations = 25;

      for (let i = 0; i < totalConversations; i += 1) {
        const title = conversationTitle(scenario, i);
        const timestamp = new Date(now - i * 60_000);
        const [insertConversation] = await connection.execute<ResultSetHeader>(
          `INSERT INTO chat_conversation (type, title, avatar_url, created_by, created_at, updated_at)
           VALUES ('GROUP', ?, NULL, ?, ?, ?)`,
          [title, ownerId, timestamp, timestamp]
        );
        const conversationId = Number(insertConversation.insertId);
        conversationIds.push(conversationId);
        conversationTitles.push(title);

        await connection.execute(
          `INSERT INTO chat_conversation_member (conversation_id, user_id, role, joined_at)
           VALUES (?, ?, 'OWNER', ?)
           ON DUPLICATE KEY UPDATE role = VALUES(role), joined_at = VALUES(joined_at)`,
          [conversationId, ownerId, timestamp]
        );
        await connection.execute(
          `INSERT INTO chat_conversation_member (conversation_id, user_id, role, joined_at)
           VALUES (?, ?, 'MEMBER', ?)
           ON DUPLICATE KEY UPDATE joined_at = VALUES(joined_at)`,
          [conversationId, memberId, timestamp]
        );

        if (i === 0) {
          for (let m = 0; m < 5; m += 1) {
            const createdAt = new Date(now - m * 30_000);
            const [insertMessage] = await connection.execute<ResultSetHeader>(
              `INSERT INTO chat_message (conversation_id, sender_id, message_type, content, media_uri, kafka_offset, created_at)
               VALUES (?, ?, 'TEXT', ?, NULL, NULL, ?)`,
              [
                conversationId,
                m % 2 === 0 ? ownerId : memberId,
                `E2E message ${m + 1} - ${scenario}`,
                createdAt,
              ]
            );
            const messageId = Number(insertMessage.insertId);
            primaryMessageIds.push(messageId);

            await connection.execute(
              `REPLACE INTO chat_message_status (message_id, user_id, delivered_at, read_at)
               VALUES (?, ?, ?, ?)`,
              [messageId, ownerId, createdAt, createdAt]
            );
            await connection.execute(
              `REPLACE INTO chat_message_status (message_id, user_id, delivered_at, read_at)
               VALUES (?, ?, ?, ?)`,
              [
                messageId,
                memberId,
                new Date(createdAt.getTime() + 5_000),
                m < 2 ? new Date(createdAt.getTime() + 15_000) : null,
              ]
            );
          }

          await connection.execute<ResultSetHeader>(
            `INSERT INTO chat_message_report
             (conversation_id, message_id, reporter_id, accused_user_id, reason, evidence, status, created_at)
             VALUES (?, ?, ?, ?, ?, ?, 'PENDING', NOW())`,
            [
              conversationId,
              primaryMessageIds[0],
              memberId,
              ownerId,
              'Inappropriate language in chat',
              `{"sample":"${scenario}"}`,
            ]
          );
        }
      }

      const [reportRow] = await connection.execute<RowDataPacket[]>(
        'SELECT id FROM chat_message_report WHERE conversation_id = ? ORDER BY id DESC LIMIT 1',
        [conversationIds[0]]
      );

      if (reportRow.length === 0) {
        throw new Error('Failed to seed message report data for E2E tests.');
      }

      await connection.commit();

      return {
        scenario,
        ownerId,
        memberId,
        conversationIds,
        conversationTitles,
        primaryConversationId: conversationIds[0],
        primaryConversationTitle: conversationTitle(scenario, 0),
        primaryMessageIds,
        reportId: Number(reportRow[0].id),
      };
    } catch (error) {
      await connection.rollback();
      throw error;
    }
  });
}

export async function cleanupChatData(seed: SeedContext | undefined): Promise<void> {
  if (!seed || seed.conversationIds.length === 0) {
    return;
  }

  await withConnection(async (connection) => {
    const ids = seed.conversationIds;
    const placeholders = ids.map(() => '?').join(',');
    await connection.execute(
      `DELETE FROM chat_message_report WHERE conversation_id IN (${placeholders})`,
      ids
    );
    await connection.execute(
      'DELETE FROM chat_user_block WHERE blocker_id = ? AND blocked_id = ?',
      [seed.ownerId, seed.memberId]
    );
    await connection.execute(
      `DELETE FROM chat_conversation WHERE id IN (${placeholders})`,
      ids
    );
  });
}

export async function fetchBlockRecord(blockerId: number, blockedId: number): Promise<boolean> {
  return withConnection(async (connection) => {
    const [rows] = await connection.execute<RowDataPacket[]>(
      'SELECT 1 FROM chat_user_block WHERE blocker_id = ? AND blocked_id = ? LIMIT 1',
      [blockerId, blockedId]
    );
    return rows.length > 0;
  });
}

export interface ReportStatusResult {
  status: string;
  resolution: string | null;
  handledBy: number | null;
}

export async function fetchReportStatus(reportId: number): Promise<ReportStatusResult | null> {
  return withConnection(async (connection) => {
    const [rows] = await connection.execute<RowDataPacket[]>(
      'SELECT status, resolution, handled_by AS handledBy FROM chat_message_report WHERE id = ? LIMIT 1',
      [reportId]
    );
    if (rows.length === 0) {
      return null;
    }
    const row = rows[0];
    return {
      status: row.status as string,
      resolution: row.resolution ?? null,
      handledBy: row.handledBy != null ? Number(row.handledBy) : null,
    };
  });
}

