import html
import json
import os
import re
import urllib.parse
import urllib.request
import time
import threading
from datetime import datetime
from zoneinfo import ZoneInfo
from http.server import BaseHTTPRequestHandler

TGJU_KEYS = [
    ("crypto-tether-irr", "تتر", ""),
    ("price_dollar_rl", "دلار", ""),
    ("geram18", "گرم", ""),
    ("sekee", "امامی", ""),
    ("ime_fund_kahroba_tsetmc", "کهربا", ""),
    ("ime_fund_ayar_tsetmc", "عیار", ""),
    ("ons", "انس", ""),
    ("oil_brent", "برنت", ""),
    ("gc30", "بورس", ""),
    ("crypto-bitcoin", "بیت‌کوین", "USD"),
]

# Preferences are per chat for the lifetime of this running instance.
CHAT_SETTINGS = {}

def settings_for(chat_id):
    return CHAT_SETTINGS.setdefault(str(chat_id), {"show_change": True, "show_time": True, "fonts": {"name": 20, "price": 20, "change": 20, "time": 20, "title": 20}})

def api_json(url, payload=None, headers=None):
    data = None if payload is None else json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers=headers or {}, method="GET" if data is None else "POST")
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            return json.loads(response.read().decode("utf-8"))
    except urllib.error.HTTPError as error:
        detail = error.read().decode("utf-8", errors="replace")[:1200]
        raise RuntimeError(f"HTTP {error.code}: {detail}") from error

def telegram(method, payload):
    token = os.environ["TGJU_BOT_TOKEN"]
    url = f"https://api.telegram.org/bot{token}/{method}"
    return api_json(url, payload, {"Content-Type": "application/json"})

def fa_digits(value):
    return str(value).translate(str.maketrans("0123456789", "۰۱۲۳۴۵۶۷۸۹"))

def numeric(value):
    try:
        return float(str(value).replace(",", "").strip())
    except (TypeError, ValueError):
        return None

def format_price(item, slug):
    if slug in ("gc30", "ons", "oil_brent", "crypto-bitcoin"):
        value = numeric(item.get("p"))
    elif slug == "crypto-tether-irr" and item.get("p_irr"):
        value = numeric(item.get("p_irr"))
        value = value / 10 if value is not None else None
    else:
        value = numeric(item.get("p"))
        value = value / 10 if value is not None else None
    if value is None:
        return "—"
    # Bitcoin, like local market indicators, is shown without decimal places.
    decimals = 2 if slug in ("ons", "oil_brent") else 0
    return fa_digits(f"{value:,.{decimals}f}")

def change_is_fresh(raw_time):
    # Match the web app: only timestamps less than five minutes old are fresh.
    value = str(raw_time or "").strip().translate(str.maketrans("۰۱۲۳۴۵۶۷۸۹", "0123456789"))
    match = re.search(r"(?:^|\s)(\d{1,2}):(\d{2})(?::(\d{2}))?(?:\s|$)", value)
    if not match:
        return False
    hour, minute, second = int(match.group(1)), int(match.group(2)), int(match.group(3) or 0)
    if hour > 23 or minute > 59 or second > 59:
        return False
    now = datetime.now(ZoneInfo("Asia/Tehran"))
    updated = now.replace(hour=hour, minute=minute, second=second, microsecond=0)
    age = (now - updated).total_seconds()
    return 0 <= age < 5 * 60

def format_change(item):
    pct = numeric(item.get("dp"))
    if pct is None:
        return "⚪ —"
    # Telegram does not support font colors; use a colored marker instead.
    if not change_is_fresh(item.get("t")):
        marker = "⚪"
    else:
        direction = str(item.get("dt", "")).strip().lower()
        marker = "🟢" if direction == "high" else ("🔴" if direction == "low" else "🟡")
    direction = str(item.get("dt", "")).strip().lower()
    sign = "+" if direction == "high" else ("−" if direction == "low" else "")
    return marker + " " + sign + fa_digits(f"{abs(pct):.2f}") + "%"

def format_time(value):
    text = str(value or "—").strip()
    # If the source includes HH:MM:SS, omit seconds.
    return fa_digits(re.sub(r"(\d{1,2}:\d{2}):\d{2}", r"\1", text))

def fetch_tsetmc(ins_code):
    url = "https://cdn.tsetmc.com/api/ClosingPrice/GetClosingPriceInfo/" + ins_code
    request = urllib.request.Request(
        url + "?_=" + str(int(time.time() * 1000)),
        headers={"Accept": "application/json, text/plain, */*"},
    )
    try:
        with urllib.request.urlopen(request, timeout=15) as response:
            payload = json.loads(response.read().decode("utf-8"))
        info = payload.get("closingPriceInfo", payload) if isinstance(payload, dict) else {}
        price = numeric(info.get("pDrCotVal"))
        yesterday = numeric(info.get("priceYesterday"))
        if price is None or price <= 0:
            raise ValueError("فیلد pDrCotVal معتبر نیست")
        change = ((price - yesterday) / yesterday * 100) if yesterday and yesterday > 0 else 0
        raw_seconds = numeric(info.get("lastHEven"))
        stamp = "—"
        if raw_seconds is not None and raw_seconds >= 0:
            seconds = int(raw_seconds)
            hour, minute, second = seconds // 10000, (seconds // 100) % 100, seconds % 100
            if hour < 24 and minute < 60 and second < 60:
                stamp = f"{hour:02d}:{minute:02d}:{second:02d}"
        return {
            "p": str(price),
            "dp": str(change),
            "dt": "high" if change > 0 else ("low" if change < 0 else ""),
            "t": stamp,
        }
    except Exception as error:
        return {"error": str(error)}


def fetch_widget_data(chat_id):
    settings = settings_for(chat_id)
    url = "https://call1.tgju.org/ajax.json?_=" + str(int(time.time() * 1000))
    data = api_json(url, headers={"Accept": "application/json", "Cache-Control": "no-cache", "Pragma": "no-cache"})
    current = data.get("current", {}) if isinstance(data, dict) else {}
    if not isinstance(current, dict):
        current = {}
    # These two fund prices must come directly from TSETMC, matching the Android widget.
    kahroba, ayar = fetch_tsetmc("25559236668122210"), fetch_tsetmc("34144395039913458")
    current["ime_fund_kahroba_tsetmc"] = kahroba
    current["ime_fund_ayar_tsetmc"] = ayar
    rows = []
    found = 0
    for slug, label, _unit in TGJU_KEYS:
        item = current.get(slug)
        if not isinstance(item, dict) or item.get("p") is None:
            if slug not in ("ime_fund_kahroba_tsetmc", "ime_fund_ayar_tsetmc"):
                continue
            item = item if isinstance(item, dict) else {}
        found += 1
        rows.append({
            "name": label,
            "price": format_price(item, slug),
            "change": format_change(item) if settings["show_change"] else "",
            "time": format_time(item.get("t")) if settings["show_time"] else "",
        })
    if not found:
        raise RuntimeError("TGJU API returned no indicators")
    return json.dumps({
        "rows": rows,
        "fonts": settings.get("fonts", {}),
        "updated": fa_digits(datetime.now(ZoneInfo("Asia/Tehran")).strftime("%H:%M")),
    }, ensure_ascii=False, separators=(",", ":"))

def hide_reply_keyboard(chat_id):
    # Telegram removes a persistent reply keyboard after receiving this service message.
    return telegram("sendMessage", {
        "chat_id": chat_id,
        "text": "\u2063",
        "reply_markup": {"remove_keyboard": True},
    })


def dashboard_text(chat_id):
    state = json.loads(fetch_widget_data(chat_id))
    lines = ["📊 داشبورد قیمت‌ها", ""]
    for item in state["rows"]:
        parts = [item["name"] + ": " + item["price"]]
        if item.get("change"):
            parts.append(item["change"])
        if item.get("time"):
            parts.append("⏱ " + item["time"])
        lines.append(" | ".join(parts))
    lines.extend(["", "آخرین دریافت: " + state["updated"]])
    return "\n".join(lines)

def dashboard_keyboard():
    return {"inline_keyboard": [[{"text": "🔄 به‌روزرسانی", "callback_data": "refresh_prices"}]]}

def send_price_dashboard(chat_id):
    return telegram("sendMessage", {
        "chat_id": chat_id,
        "text": dashboard_text(chat_id),
        "reply_markup": dashboard_keyboard(),
        "disable_web_page_preview": True,
    })

def handle_price_callback(callback):
    callback_id = callback.get("id")
    message = callback.get("message") or {}
    chat_id = (message.get("chat") or {}).get("id")
    message_id = message.get("message_id")
    if callback.get("data") != "refresh_prices" or not chat_id or not message_id:
        telegram("answerCallbackQuery", {"callback_query_id": callback_id})
        return
    telegram("answerCallbackQuery", {"callback_query_id": callback_id, "text": "در حال به‌روزرسانی…"})
    try:
        telegram("editMessageText", {
            "chat_id": chat_id,
            "message_id": message_id,
            "text": dashboard_text(chat_id),
            "reply_markup": dashboard_keyboard(),
            "disable_web_page_preview": True,
        })
    except Exception as error:
        if "message is not modified" not in str(error).lower():
            raise

def reply(chat_id, text, markup=None):
    payload = {"chat_id": chat_id, "text": text, "parse_mode": "HTML", "disable_web_page_preview": True}
    if markup:
        payload["reply_markup"] = markup
    return telegram("sendMessage", payload)

class handler(BaseHTTPRequestHandler):
    def do_POST(self):
        secret = os.environ.get("TGJU_WEBHOOK_SECRET", "")
        received = self.headers.get("X-Telegram-Bot-Api-Secret-Token", "")
        if secret and received != secret:
            self.send_response(403)
            self.end_headers()
            self.wfile.write(b"forbidden")
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            update = json.loads(self.rfile.read(length).decode("utf-8"))
        except Exception as error:
            self.log_error("Invalid Telegram webhook request: %s", error)
            self.send_response(200)
            self.end_headers()
            self.wfile.write(b"ok")
            return

        # Acknowledge Telegram immediately. Price providers can be slow, so do not
        # keep the webhook request (or Render's health checks) waiting for them.
        self.send_response(200)
        self.end_headers()
        self.wfile.write(b"ok")
        threading.Thread(target=self.process_update, args=(update,), daemon=True).start()

    def process_update(self, update):
        try:
            message = update.get("message") or update.get("edited_message")
            callback = update.get("callback_query")
            if callback:
                handle_price_callback(callback)
            elif message:
                chat_id = message.get("chat", {}).get("id")
                command = str(message.get("text", "")).strip().lower()
                command_name = command.split()[0].split("@")[0] if command else ""
                if command_name in ("/start", "/price", "/prices", "/widget", "/settings") or command in ("تنظیمات", "داشبورد", "قیمت", "قیمت‌ها", "قیمت ها", "بروزرسانی"):
                    try:
                        send_price_dashboard(chat_id)
                    except Exception as error:
                        self.log_error("Dashboard send failed: %s", error)
                        detail = html.escape(str(error)[:900])
                        reply(chat_id, "⚠️ خطای واقعی هنگام ارسال داشبورد:\\n<code>" + detail + "</code>")
                else:
                    reply(chat_id, "برای نمایش داشبورد، دستور /start را بفرستید.")
        except Exception as error:
            self.log_error("Telegram update processing failed: %s", error)

    def do_GET(self):
        self.send_response(200)
        self.send_header("Content-Type", "text/plain; charset=utf-8")
        self.end_headers()
        self.wfile.write("TGJU Telegram bot webhook is running".encode("utf-8"))

    def do_HEAD(self):
        self.send_response(200)
        self.end_headers()
