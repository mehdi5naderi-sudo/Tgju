// Send the live price dashboard as a native Telegram HTML widget.
import { api } from 'sdk';
import { getDashboardData } from '../lib/prices.js';
import { getPriceWidgetHtml } from '../lib/widget.js';

export default async function (message) {
  const incoming = String(message.text ?? '').trim().toLowerCase();
  const command = incoming.split(/\s+/)[0].split('@')[0];
  if (!['/start', '/price', '/prices'].includes(command)) return;

  try {
    const rows = await getDashboardData();
    await api.sendWidget({
      chat_id: message.chat.id,
      html: getPriceWidgetHtml(),
      chat_data: JSON.stringify(rows),
      allow_queries: true,
      caption: '📊 داشبورد قیمت‌ها • منبع: TGJU',
    });
  } catch (error) {
    await api.sendMessage({
      chat_id: message.chat.id,
      text: '❌ دریافت داشبورد ناموفق بود: ' + String(error?.message ?? error).slice(0, 500),
    });
  }
}
