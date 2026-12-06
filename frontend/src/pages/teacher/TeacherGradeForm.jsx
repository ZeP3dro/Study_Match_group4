import { useState } from 'react';
import { recordTeacherGrade } from '../../services/teachingService';
import { formatGrade } from '../../utils/format';

/**
 * UC09: grade of one student. A lower grade only replaces the recorded one after the teacher
 * confirms that it is a correction.
 */
export default function TeacherGradeForm({ courseUnitId, enrolment, onChange, onError }) {
  const [grade, setGrade] = useState(enrolment.grade ?? '');
  const [saving, setSaving] = useState(false);

  async function save(event) {
    event.preventDefault();
    setSaving(true);
    onError('');
    try {
      const result = await recordTeacherGrade(courseUnitId, enrolment.enrolmentId, Number(grade), false);
      if (result.higherGradeKept) {
        const isCorrection = window.confirm(
          `${enrolment.studentName} já tem ${formatGrade(result.grade)} e a nota mais alta foi mantida. Queres corrigir a nota para ${formatGrade(grade)}?`
        );
        if (isCorrection) {
          await recordTeacherGrade(courseUnitId, enrolment.enrolmentId, Number(grade), true);
        }
      }
      onChange();
    } catch (error) {
      onError(error.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <form className="form-actions" onSubmit={save}>
      <input
        className="input"
        style={{ width: 85 }}
        aria-label={`Nota de ${enrolment.studentName}`}
        required
        type="number"
        min="0"
        max="20"
        step="0.1"
        value={grade}
        onChange={(event) => setGrade(event.target.value)}
      />
      <button className="button" disabled={saving}>
        {saving ? 'A guardar…' : 'Guardar nota'}
      </button>
    </form>
  );
}
