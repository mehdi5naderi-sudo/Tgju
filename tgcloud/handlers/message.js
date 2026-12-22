// Telegram handler: compact TGJU-only dashboard.
import { api } from 'sdk';
import { getDashboard } from '../lib/prices.js';

const refreshKeyboard = {
  inline_keyboard: [[{ text: '🔄 بروزرسانی', callback_data: 'refresh_prices' }]],
};

export default async function (message) {
  const incoming = String(message.text ?? '').trim().toLowerCase();
  const command = incoming.split(/\s+/)[0].split('@')[0];
  if (!['/start', '/price', '/prices'].includes(command)) return;

  try {
    const dashboard = await getDashboard();
    await api.sendMessage({
      chat_id: message.chat.id,
      text: dashboard,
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
