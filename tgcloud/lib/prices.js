// Price sources: TGJU for public market data, TSETMC for Kahroba and Ayar funds.
import { fetch } from 'sdk';

const ITEMS = [
  ['crypto-tether-irr', 'تتر', 'local'],
  ['price_dollar_rl', 'دلار', 'local'],
  ['geram18', 'گرم ۱۸', 'local'],
  ['sekee', 'امامی', 'local'],
  ['ime_fund_kahroba_tsetmc', 'کهربا', 'local'],
  ['ime_fund_ayar_tsetmc', 'عیار', 'local'],
  ['ons', 'انس', 'usd'],
  ['oil_brent', 'نفت برنت', 'usd'],
  ['crypto-bitcoin', 'بیت‌کوین', 'usd'],
];

const digits = value => String(value).replace(/[0-9]/g, d => '۰۱۲۳۴۵۶۷۸۹'[Number(d)]);
const number = value => {
  const n = Number(String(value ?? '').replace(/,/g, '').trim());
  return Number.isFinite(n) ? n : null;
};

function price(item, slug, unit) {
  let value;
  if (slug === 'crypto-tether-irr' && item.p_irr != null) {
    value = number(item.p_irr);
    if (value != null) value /= 10;
  } else {
    value = number(item.p);
    if (value != null && unit === 'local') value /= 10;
  }
  if (value == null) return '—';
  const decimals = slug === 'ons' || slug === 'oil_brent' ? 2 : 0;
  return digits(value.toLocaleString('en-US', {
    minimumFractionDigits: decimals,
    maximumFractionDigits: decimals,
    useGrouping: true,
  }));
}

function tehranClock() {
  return new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Asia/Tehran', hour: '2-digit', minute: '2-digit', second: '2-digit',
    hourCycle: 'h23',
  }).format(new Date());
}

function isFresh(raw) {
  const match = String(raw ?? '').replace(/[۰-۹]/g, d => String('۰۱۲۳۴۵۶۷۸۹'.indexOf(d)))
    .match(/(?:^|\s)(\d{1,2}):(\d{2})(?::(\d{2}))?(?:\s|$)/);
  if (!match) return false;
  const now = tehranClock().split(':').map(Number);
  const updated = [Number(match[1]), Number(match[2]), Number(match[3] || 0)];
  const age = (now[0] * 3600 + now[1] * 60 + now[2]) -
    (updated[0] * 3600 + updated[1] * 60 + updated[2]);
  return age >= 0 && age < 300;
}

function change(item) {
  const pct = number(item.dp);
  if (pct == null) return '⚪ —';
  const direction = String(item.dt ?? '').toLowerCase();
  const fresh = isFresh(item.t);
  const marker = !fresh ? '⚪' : direction === 'high' ? '🟢' : direction === 'low' ? '🔴' : '🟡';
  const sign = direction === 'high' ? '+' : direction === 'low' ? '−' : '';
  return marker + ' ' + sign + digits(Math.abs(pct).toFixed(2)) + '%';
}

function time(value) {
  return digits(String(value ?? '—').trim().replace(/(\d{1,2}:\d{2}):\d{2}/, '$1'));
}

async function tsetmc(insCode) {
  if (typeof AbortSignal === 'undefined' || typeof AbortSignal.timeout !== 'function') {
    throw new Error('TSETMC: قابلیت timeout در محیط اجرا در دسترس نیست.');
  }

  let response;
  try {
    response = await fetch('https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/' +
      insCode + '?_=' + Date.now(), {
        headers: { Accept: 'application/json, text/plain, */*' },
        signal: AbortSignal.timeout(12000),
      });
  } catch (error) {
    if (error?.name === 'TimeoutError' || error?.name === 'AbortError') {
      throw new Error('TSETMC: درخواست پس از ۱۲ ثانیه timeout شد؛ سرور پاسخ نداد.');
    }
    throw new Error('TSETMC: خطای شبکه: ' + (error?.message ?? String(error)));
  }

  if (!response.ok) {
    throw new Error('TSETMC: پاسخ HTTP ' + response.status + ' ' + (response.statusText ?? ''));
  }

  let payload;
  try {
    payload = await response.json();
  } catch (error) {
    throw new Error('TSETMC: پاسخ رسید اما JSON قابل‌خواندن نبود: ' + (error?.message ?? String(error)));
  }

  const info = payload?.closingPriceInfo ?? payload ?? {};
  const p = number(info.pDrCotVal);
  const yesterday = number(info.priceYesterday);
  if (p == null || p <= 0) {
    throw new Error('TSETMC: قیمت معتبر در پاسخ نیست؛ فیلدهای دریافتی: ' +
      Object.keys(info).slice(0, 15).join(', '));
  }
  const pct = yesterday && yesterday > 0 ? (p - yesterday) / yesterday * 100 : 0;
  const raw = number(info.lastHEven);
  let stamp = '—';
  if (raw != null && raw >= 0) {
    const seconds = Math.trunc(raw);
    const h = Math.floor(seconds / 10000);
    const m = Math.floor(seconds / 100) % 100;
    const s = seconds % 100;
    if (h < 24 && m < 60 && s < 60) stamp = [h, m, s].map(x => String(x).padStart(2, '0')).join(':');
  }
  return { p: String(p), dp: String(pct), dt: pct > 0 ? 'high' : pct < 0 ? 'low' : '', t: stamp };
}

export async function getDashboard(onProgress = async () => {}) {
  let response;
  try {
    await onProgress('مرحله ۱ از ۵: اتصال به منبع TGJU...');
    response = await fetch('https://call1.tgju.org/ajax.json?_=' + Date.now(), {
      headers: { Accept: 'application/json', 'Cache-Control': 'no-cache', Pragma: 'no-cache' },
    });
  } catch (error) {
    throw new Error('TGJU: خطا در اتصال یا دریافت پاسخ: ' + (error?.message ?? String(error)));
  }
  if (!response.ok) throw new Error('TGJU: پاسخ HTTP ' + response.status);
  let data;
  try { data = await response.json(); }
  catch (error) { throw new Error('TGJU: پاسخ دریافت شد اما JSON معتبر نبود: ' + (error?.message ?? String(error))); }
  const current = data?.current;
  if (!current || typeof current !== 'object') throw new Error('TGJU: پاسخ معتبر است اما بخش current در آن پیدا نشد.');
  await onProgress('مرحله ۲ از ۵: پاسخ TGJU دریافت شد. در حال بررسی قیمت‌ها...');

  await onProgress('مرحله ۳ از ۵: دریافت اطلاعات صندوق کهربا از TSETMC...');
  const kahroba = await Promise.allSettled([tsetmc('25559236668122210')]);
  if (kahroba[0].status === 'fulfilled') current.ime_fund_kahroba_tsetmc = kahroba[0].value;
  else await onProgress('⚠️ خطای کهربا در TSETMC: ' + (kahroba[0].reason?.message ?? String(kahroba[0].reason)));

  await onProgress('مرحله ۴ از ۵: دریافت اطلاعات صندوق عیار از TSETMC...');
  const ayar = await Promise.allSettled([tsetmc('34144395039913458')]);
  if (ayar[0].status === 'fulfilled') current.ime_fund_ayar_tsetmc = ayar[0].value;
  else await onProgress('⚠️ خطای عیار در TSETMC: ' + (ayar[0].reason?.message ?? String(ayar[0].reason)));
  await onProgress('مرحله ۵ از ۵: آماده‌سازی داشبورد...');

  const lines = ['📊 داشبورد قیمت‌ها', ''];
  let count = 0;
  for (const [slug, label, unit] of ITEMS) {
    const item = current[slug];
    if (!item || (item.p == null && !item.p_irr)) continue;
    const parts = [label + ': ' + price(item, slug, unit), change(item)];
    if (item.t) parts.push('⏱ ' + time(item.t));
    lines.push(parts.join(' | '));
    count++;
  }
  if (!count) throw new Error('داده‌ای از منابع قیمت دریافت نشد.');
  lines.push('', 'آخرین دریافت: ' + digits(tehranClock().slice(0, 5)));
  return lines.join('\n');
}
