// Handle refresh requests originating inside the Telegram HTML widget.
import { api } from 'sdk';
import { getDashboardData } from '../lib/prices.js';

export default async function (query) {
  if (query.data !== 'refresh' || !query.chat || !query.message_id) {
    await api.answerWidgetQuery({
      widget_query_id: query.id,
      data: JSON.stringify({ error: 'درخواست نامعتبر است.' }),
    });
    return;
  }

  try {
    const rows = await getDashboardData();
    const data = JSON.stringify(rows);
    try {
      await api.editMessageWidgetData({
        chat_id: query.chat.id,
        message_id: query.message_id,
        chat_data: data,
      });
    } catch (error) {
      // Unchanged data is still a successful refresh.
      if (!String(error?.description ?? error?.message ?? error).includes('message is not modified')) {
        throw error;
      }
    }
    await api.answerWidgetQuery({
      widget_query_id: query.id,
      data,
    });
  } catch (error) {
    const message = String(error?.description ?? error?.message ?? error).slice(0, 180);
    await api.answerWidgetQuery({
      widget_query_id: query.id,
      data: JSON.stringify({ error: message }),
    });
  }
}
