// Inline refresh button handler.
import { api } from 'sdk';
import { getDashboard } from '../lib/prices.js';

const refreshKeyboard = {
  inline_keyboard: [[{ text: '🔄 بروزرسانی', callback_data: 'refresh_prices' }]],
};

export default async function (query) {
  if (query.data !== 'refresh_prices' || !query.message) return;

  await api.answerCallbackQuery({ callback_query_id: query.id, text: 'در حال بروزرسانی...' });

  const chat_id = query.message.chat.id;
  const message_id = query.message.message_id;
  try {
    const dashboard = await getDashboard();
    await api.editMessageText({
      chat_id,
      message_id,
      text: dashboard,
      parse_mode: 'HTML',
      reply_markup: refreshKeyboard,
      disable_web_page_preview: true,
    });
  } catch (error) {
    const errorText = String(error?.message ?? error);

    // Telegram returns this when the fetched prices and keyboard are unchanged.
    // That means the refresh succeeded; there is simply nothing to edit.
    if (errorText.includes('message is not modified')) return;

    await api.editMessageText({
      chat_id,
      message_id,
      text: '❌ دریافت قیمت‌ها ناموفق بود: ' + errorText.slice(0, 500),
      reply_markup: refreshKeyboard,
    });
  }
}
