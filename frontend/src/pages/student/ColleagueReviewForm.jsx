import { useState } from 'react';
import RatingSelect from '../../components/RatingSelect';
import { reviewColleague } from '../../services/groupingService';
import { REVIEW_CRITERIA } from '../../utils/format';

/**
 * UC22: the review of one colleague: four ratings from 1 to 5 and an optional comment.
 * Saving again edits the review.
 */
export default function ColleagueReviewForm({ contextId, colleague, review, onError }) {
  const [form, setForm] = useState({
    commitment: review?.commitment ?? '',
    knowledge: review?.knowledge ?? '',
    communication: review?.communication ?? '',
    reliability: review?.reliability ?? '',
    comment: review?.comment ?? ''
  });
  const [saved, setSaved] = useState(Boolean(review));
  const [saving, setSaving] = useState(false);

  function change(field, value) {
    setForm({ ...form, [field]: value });
    setSaved(false);
  }

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    onError('');
    try {
      await reviewColleague(contextId, colleague.studentId, {
        commitment: Number(form.commitment),
        knowledge: Number(form.knowledge),
        communication: Number(form.communication),
        reliability: Number(form.reliability),
        comment: form.comment
      });
      setSaved(true);
    } catch (error) {
      onError(error.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <form className="form" onSubmit={save}>
      <div className="form-row">
        {REVIEW_CRITERIA.map((criterion) => (
          <label key={criterion.key} className="field">
            <span className="field__label">{criterion.label}</span>
            <RatingSelect
              label={`${criterion.label} de ${colleague.name}`}
              value={form[criterion.key]}
              onChange={(value) => change(criterion.key, value)}
            />
          </label>
        ))}
      </div>
      <label className="field">
        <span className="field__label">Comentário (opcional)</span>
        <textarea
          className="input"
          rows="2"
          maxLength="500"
          value={form.comment}
          onChange={(event) => change('comment', event.target.value)}
        />
      </label>
      <div className="form-actions">
        <button className="button button--primary" disabled={saving}>
          {saving ? 'A guardar…' : 'Guardar avaliação'}
        </button>
        {saved && <span className="badge">Guardada</span>}
      </div>
    </form>
  );
}
