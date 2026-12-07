import { useState } from 'react';
import Card from '../../components/Card';
import Field from '../../components/Field';
import { scheduleReviewPeriod } from '../../services/groupingService';

const REVIEW_STATE_LABELS = {
  NOT_SCHEDULED: 'Por definir',
  NOT_STARTED: 'Abre quando a atividade terminar',
  OPEN: 'A decorrer',
  CLOSED: 'Terminado'
};

/**
 * UC22: the teacher defines when the activity ends and until when the students can review
 * each other. The teacher never sees the reviews.
 */
export default function ReviewPeriodCard({ context, onChange, onError }) {
  const [activityEndDate, setActivityEndDate] = useState(context.activityEndDate ?? '');
  const [reviewPeriodEnd, setReviewPeriodEnd] = useState(context.reviewPeriodEnd ?? '');
  const [saving, setSaving] = useState(false);

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    onError('');
    try {
      await scheduleReviewPeriod(context.id, activityEndDate, reviewPeriodEnd);
      onChange();
    } catch (error) {
      onError(error.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <Card title="Avaliação entre colegas" subtitle={REVIEW_STATE_LABELS[context.reviewState]}>
      <form className="form" onSubmit={save}>
        <div className="form-row">
          <Field label="Fim da atividade">
            <input
              className="input"
              type="date"
              required
              value={activityEndDate}
              onChange={(event) => setActivityEndDate(event.target.value)}
            />
          </Field>
          <Field label="Fim das avaliações">
            <input
              className="input"
              type="date"
              required
              value={reviewPeriodEnd}
              onChange={(event) => setReviewPeriodEnd(event.target.value)}
            />
          </Field>
        </div>
        <div className="form-actions">
          <button className="button" disabled={saving}>
            {saving ? 'A guardar…' : 'Guardar datas'}
          </button>
        </div>
      </form>
    </Card>
  );
}
