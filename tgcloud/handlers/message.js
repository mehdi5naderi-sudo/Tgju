// The Telegram webhook is synchronized by the deployment workflow.
import { api } from 'sdk';
import { getDashboard } from '../lib/prices.js';

export default async function (message) {
  const text = String(message.text ?? '').trim().toLowerCase();
  const command = text.split(/\s+/)[0].split('@')[0];
  if (!['/start', '/price', '/prices'].includes(command)) return;

  // Send an immediate acknowledgement so webhook/handler execution is visible.
  await api.sendMessage({
    chat_id: message.chat.id,
    text: '✅ ربات فعال است و پیام شما را دریافت کرد. در حال دریافت قیمت‌ها...',
  });

  try {
    const dashboard = await getDashboard();
    await api.sendMessage({
      chat_id: message.chat.id,
      text: dashboard,
      disable_web_page_preview: true,
    });
  } catch (error) {
    console.log('Dashboard error:', error?.message ?? String(error));
    await api.sendMessage({
      chat_id: message.chat.id,
      text: '⚠️ ربات فعال است، اما دریافت قیمت‌ها با خطا مواجه شد. کمی بعد دوباره تلاش کنید.',
    });
  }
}
