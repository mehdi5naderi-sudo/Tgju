// Send the live price dashboard as a regular Telegram HTML message.
import { api } from 'sdk';
import { getDashboardData } from '../lib/prices.js';

const refreshKeyboard = {
  inline_keyboard: [[{ text: '🔄 بروزرسانی', callback_data: 'refresh_prices' }]],
};

const escapeHtml = value => String(value)
  .replace(/&/g, '&amp;')
  .replace(/</g, '&lt;')
  .replace(/>/g, '&gt;')
  .replace(/"/g, '&quot;');

function formatDashboard(rows) {
  return '📊 <b>داشبورد قیمت‌ها</b>\n\n' + rows.map(row =>
    '<b>' + escapeHtml(row.label) + ': ' + escapeHtml(row.price) + '</b> | ' +
    escapeHtml(row.change) + ' | ⏱ ' + escapeHtml(row.time)
  ).join('\n') + '\n\n<i>منبع: TGJU</i>';
}

export default async function (message) {
  const incoming = String(message.text ?? '').trim().toLowerCase();
  const command = incoming.split(/\\s+/)[0].split('@')[0];
  if (!['/start', '/price', '/prices'].includes(command)) return;

  try {
    const rows = await getDashboardData();
    await api.sendMessage({
      chat_id: message.chat.id,
      text: formatDashboard(rows),
      parse_mode: 'HTML',
      reply_markup: refreshKeyboard,
      disable_web_page_preview: true,
    });
  } catch (error) {
    await api.sendMessage({
      chat_id: message.chat.id,
      text: '❌ دریافت قیمت‌ها ناموفق بود: ' + String(error?.message ?? error).slice(0, 500),
    });
  }
}
