import { api } from 'sdk';

export default async function (message) {
  if (message.text !== '/start') return;

  await api.sendMessage({
    chat_id: message.chat.id,
    text: 'سلام! 🎉\nربات آزمایشی Telegram Serverless با موفقیت اجرا شد.'
  });
}
