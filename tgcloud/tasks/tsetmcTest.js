// Run one direct TSETMC request outside the incoming Telegram update.
import { api, fetch } from 'sdk';

function errorText(error) {
  return String(error?.message ?? error ?? 'خطای نامشخص').slice(0, 700);
}

export default async function ({ chatId, insCode, label }) {
  const started = Date.now();
  const url = 'https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/' + insCode;

  try {
    // Deliberately no AbortSignal.timeout: this runtime does not provide it.
    // The background task keeps a slow request from blocking the message handler.
    const response = await fetch(url, {
      headers: { Accept: 'application/json, text/plain, */*' },
    });
    const body = await response.text();
    const elapsed = Date.now() - started;

    if (!response.ok) {
      await api.sendMessage({
        chat_id: chatId,
        text: label + ': پاسخ HTTP ' + response.status + ' (' + elapsed + ' ms)',
      });
      return;
    }

    let payload;
    try {
      payload = JSON.parse(body);
    } catch {
      await api.sendMessage({
        chat_id: chatId,
        text: label + ': پاسخ دریافت شد، اما JSON معتبر نیست (' + elapsed + ' ms)',
      });
      return;
    }

    const info = payload?.closingPriceInfo ?? payload ?? {};
    const price = Number(info.pDrCotVal);
    if (!Number.isFinite(price) || price <= 0) {
      await api.sendMessage({
        chat_id: chatId,
        text: label + ': اتصال پاسخ داد، اما قیمت معتبر در JSON پیدا نشد (' + elapsed + ' ms)',
      });
      return;
    }

    await api.sendMessage({
      chat_id: chatId,
      text: label + ': اتصال موفق؛ قیمت خام ' + price + ' ریال؛ زمان پاسخ ' + elapsed + ' ms',
    });
  } catch (error) {
    await api.sendMessage({
      chat_id: chatId,
      text: label + ': خطای درخواست: ' + errorText(error) + ' (' + (Date.now() - started) + ' ms)',
    });
  }
}
