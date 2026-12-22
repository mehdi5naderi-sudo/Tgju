// Telegram handler with a direct TSETMC diagnostic command.
import { api, tasks } from 'sdk';
import { getDashboard } from '../lib/prices.js';

function errorText(error) {
  return String(error?.message ?? error ?? 'خطای نامشخص').slice(0, 700);
}

async function testTsetmc(insCode, label) {
  const url = 'https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/' + insCode;
  const started = Date.now();
  try {
    if (typeof AbortSignal === 'undefined' || typeof AbortSignal.timeout !== 'function') {
      return label + ': این محیط قابلیت AbortSignal.timeout را ندارد؛ درخواست برای جلوگیری از توقف نامحدود اجرا نشد.';
    }
    const response = await fetch(url, {
      headers: { Accept: 'application/json, text/plain, */*' },
      signal: AbortSignal.timeout(8000),
    });
    const body = await response.text();
    const elapsed = Date.now() - started;
    if (!response.ok) {
      return label + ': پاسخ HTTP ' + response.status + ' (' + elapsed + ' ms)';
    }
    let payload;
    try {
      payload = JSON.parse(body);
    } catch {
      return label + ': پاسخ رسید، اما JSON معتبر نیست (' + elapsed + ' ms)';
    }
    const info = payload?.closingPriceInfo ?? payload ?? {};
    const price = Number(info.pDrCotVal);
    if (!Number.isFinite(price) || price <= 0) {
      return label + ': اتصال برقرار شد، اما قیمت معتبر در JSON نیست (' + elapsed + ' ms)';
    }
    return label + ': موفق؛ قیمت خام ' + price + ' ریال، زمان پاسخ ' + elapsed + ' ms';
  } catch (error) {
    return label + ': خطای شبکه/مهلت: ' + errorText(error) + ' (' + (Date.now() - started) + ' ms)';
  }
}

export default async function (message) {
  const incoming = String(message.text ?? '').trim().toLowerCase();
  const command = incoming.split(/\s+/)[0].split('@')[0];
  if (!['/start', '/price', '/prices', '/tsetmc-test'].includes(command)) return;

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

  if (command === '/tsetmc-test') {
    try {
      await tasks.enqueue('tsetmcTest', { chatId: chat_id, insCode: '25559236668122210', label: 'کهربا' });
      await tasks.enqueue('tsetmcTest', { chatId: chat_id, insCode: '34144395039913458', label: 'عیار' });
      await api.sendMessage({ chat_id, text: 'آزمایش هر دو صندوق در صف کارهای پس‌زمینه قرار گرفت. نتیجه‌ها جداگانه ارسال می‌شوند.' });
    } catch (error) {
      await api.sendMessage({ chat_id, text: 'ثبت آزمایش پس‌زمینه ناموفق بود: ' + errorText(error) });
    }
    return;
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
