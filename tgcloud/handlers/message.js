// Diagnostic Telegram handler: reports each stage and the exact failing source.
import { api } from 'sdk';
import { getDashboard } from '../lib/prices.js';

function errorText(error) {
  return String(error?.message ?? error ?? 'خطای نامشخص').slice(0, 700);
}

export default async function (message) {
  const incoming = String(message.text ?? '').trim().toLowerCase();
  const command = incoming.split(/\s+/)[0].split('@')[0];
  if (!['/start', '/price', '/prices'].includes(command)) return;

  const chat_id = message.chat.id;
  try {
    await api.sendMessage({
      chat_id,
      text: '✅ مرحله ۰: پیام شما به ربات رسید و اجرای برنامه شروع شد.',
    });
  } catch (error) {
    console.log('Telegram acknowledgement failed:', errorText(error));
    throw error;
  }

  try {
    const dashboard = await getDashboard(async status => {
      await api.sendMessage({ chat_id, text: '🔎 ' + status });
    });

    await api.sendMessage({
      chat_id,
      text: '✅ دریافت و پردازش قیمت‌ها کامل شد. در حال ارسال داشبورد...',
    });
    await api.sendMessage({
      chat_id,
      text: dashboard,
      disable_web_page_preview: true,
    });
  } catch (error) {
    const detail = errorText(error);
    console.log('Dashboard diagnostic error:', detail);
    try {
      await api.sendMessage({
        chat_id,
        text: '❌ عملیات در این مرحله متوقف شد.\nعلت: ' + detail,
      });
    } catch (sendError) {
      console.log('Could not send diagnostic to Telegram:', errorText(sendError));
      throw sendError;
    }
  }
}
