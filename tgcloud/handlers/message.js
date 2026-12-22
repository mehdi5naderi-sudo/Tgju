// Telegram handler: send only the prices and attach a refresh button.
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
    const sent = await api.sendMessage({
      chat_id: message.chat.id,
      text: dashboard,
      parse_mode: 'HTML',
      disable_web_page_preview: true,
    });

    // Attach the inline keyboard explicitly after creating the message.
    try {
      await api.editMessageReplyMarkup({
        chat_id: message.chat.id,
        message_id: sent.message_id,
        reply_markup: refreshKeyboard,
      });
    } catch (error) {
      console.error('Could not attach refresh button:', error);
    }
  } catch (error) {
    await api.sendMessage({
      chat_id: message.chat.id,
      text: '❌ دریافت قیمت‌ها ناموفق بود: ' + String(error?.message ?? error).slice(0, 500),
    });
  }
}
