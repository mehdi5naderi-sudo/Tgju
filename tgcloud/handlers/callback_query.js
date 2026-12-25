// Keep refresh support for older text dashboards already in the chat.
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

export default async function (query) {
  if (query.data !== 'refresh_prices' || !query.message) return;
  await api.answerCallbackQuery({ callback_query_id: query.id, text: 'در حال بروزرسانی...' });

  const chat_id = query.message.chat.id;
  const message_id = query.message.message_id;
  try {
    const rows = await getDashboardData();
    const text = '📊 <b>داشبورد قیمت‌ها</b>\n\n' + rows.map(row =>
      escapeHtml(row.change) + ' | ' + escapeHtml(row.time) + ' | <b>' + escapeHtml(row.label) + ': ' + escapeHtml(row.price) + '</b>'
    ).join('\n') + '\n\n<i>منبع: TGJU</i>';
    await api.editMessageText({
      chat_id,
      message_id,
      text,
      parse_mode: 'HTML',
      reply_markup: refreshKeyboard,
      disable_web_page_preview: true,
    });
  } catch (error) {
    const errorText = String(error?.description ?? error?.message ?? error);
    if (errorText.includes('message is not modified')) return;
    await api.editMessageText({
      chat_id,
      message_id,
      text: '❌ دریافت قیمت‌ها ناموفق بود: ' + errorText.slice(0, 500),
      reply_markup: refreshKeyboard,
    });
  }
}
