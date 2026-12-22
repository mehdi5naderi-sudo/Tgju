// Telegram handler with a direct TSETMC diagnostic command.
import { api, fetch } from 'sdk';
import { getDashboard } from '../lib/prices.js';

function errorText(error) {
  return String(error?.message ?? error ?? 'خطای نامشخص').slice(0, 700);
}

async function testTsetmc(insCode, label) {
  const url = 'https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/' + insCode;
  const started = Date.now();
  try {
    const response = await fetch(url, {
      headers: { Accept: 'application/json, text/plain, */*' },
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
    return label + ': خطای شبکه: ' + errorText(error);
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
    await api.sendMessage({
      chat_id,
      text: '🧪 آزمایش مستقیم از محیط Telegram Serverless شروع شد. هر دو صندوق هم‌زمان بررسی می‌شوند...',
    });
    const results = await Promise.all([
      testTsetmc('25559236668122210', 'کهربا'),
      testTsetmc('34144395039913458', 'عیار'),
    ]);
    await api.sendMessage({
      chat_id,
      text: 'نتیجه آزمایش مستقیم TSETMC در محیط تلگرام:\n\n' + results.join('\n'),
    });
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
