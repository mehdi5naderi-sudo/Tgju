// All dashboard prices are sourced exclusively from TGJU.
import { fetch } from 'sdk';

const ITEMS = [
  ['crypto-tether-irr', 'تتر', 'local'],
  ['price_dollar_rl', 'دلار', 'local'],
  ['geram18', 'گرم ۱۸', 'local'],
  ['sekee', 'امامی', 'local'],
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
  const fixed = value.toFixed(decimals);
  const [whole, fraction] = fixed.split('.');
  const grouped = whole.replace(/\B(?=(\d{3})+(?!\d))/g, ',');
  return digits(fraction == null ? grouped : grouped + '.' + fraction);
}

function tehranClock() {
  const d = new Date(Date.now() + 210 * 60 * 1000);
  return [d.getUTCHours(), d.getUTCMinutes(), d.getUTCSeconds()]
    .map(v => String(v).padStart(2, '0')).join(':');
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
  return marker + ' ' + sign + digits(Math.abs(pct).toFixed(2));
}

function time(value) {
  const normalized = String(value ?? '—').trim()
    .replace(/[۰-۹]/g, d => String('۰۱۲۳۴۵۶۷۸۹'.indexOf(d)));
  const withoutSeconds = normalized.replace(/(\d{1,2}:\d{2}):\d{2}(?=\D|$)/, '$1');
  return digits(withoutSeconds);
}

export async function getDashboardData() {
  let response;
  try {
    response = await fetch('https://call1.tgju.org/ajax.json?_=' + Date.now(), {
      headers: { Accept: 'application/json', 'Cache-Control': 'no-cache', Pragma: 'no-cache' },
    });
  } catch (error) {
    throw new Error('خطا در اتصال به TGJU: ' + (error?.message ?? String(error)));
  }
  if (!response.ok) throw new Error('خطای TGJU: پاسخ HTTP ' + response.status);
  let data;
  try { data = await response.json(); }
  catch (error) { throw new Error('پاسخ TGJU معتبر نیست: ' + (error?.message ?? String(error))); }
  const current = data?.current;
  if (!current || typeof current !== 'object') throw new Error('داده‌های TGJU قابل خواندن نیست.');

  const rows = [];
  for (const [slug, label, unit] of ITEMS) {
    try {
      const item = current[slug];
      if (!item || (item.p == null && !item.p_irr)) continue;
      rows.push({
        label,
        price: price(item, slug, unit),
        change: change(item),
        time: item.t ? time(item.t) : '—',
      });
    } catch (error) {
      throw new Error('خطا در پردازش ' + label + ': ' + (error?.message ?? String(error)));
    }
  }
  if (!rows.length) throw new Error('داده‌ای از TGJU دریافت نشد.');
  return rows;
}


// Backward-compatible export for the previously deployed text refresh handler.
export async function getDashboard() {
  const rows = await getDashboardData();
  const escapeHtml = value => String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
  return rows.map(row =>
    '<b>' + escapeHtml(row.label) + ': ' + escapeHtml(row.price) + '</b> | ' +
    '<i>' + escapeHtml(row.change) + ' | ' + escapeHtml(row.time) + '</i>'
  ).join('\n');
}
