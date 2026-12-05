import { useState } from 'react';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import Field from '../../components/Field';
import { createContext } from '../../services/groupingService';

/**
 * UC17: creates a grouping context for one of the teacher's course units.
 * The group size is not asked: the system always uses groups of 4 or 5.
 */
export default function ContextForm({ courseUnits, onCreated }) {
  const [courseUnitId, setCourseUnitId] = useState(courseUnits[0]?.courseUnitId ?? '');
  const [activityName, setActivityName] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setFieldErrors({});
    setSaving(true);
    try {
      const context = await createContext({ courseUnitId: Number(courseUnitId), activityName });
      onCreated(context);
    } catch (createError) {
      // Mostra a regra que falhou, por exemplo UC sem área ou poucos estudantes.
      setError(createError.message);
      setFieldErrors(createError.fieldErrors || {});
    } finally {
      setSaving(false);
    }
  }

  if (courseUnits.length === 0) {
    return (
      <Card title="Contexto da atividade">
        <Alert type="warning">
          Ainda não tens unidades curriculares atribuídas. Fala com a administração académica.
        </Alert>
      </Card>
    );
  }

  return (
    <Card title="Contexto da atividade">
      <form className="form" onSubmit={handleSubmit} noValidate>
        <Field label="Unidade curricular atribuída" error={fieldErrors.courseUnitId}>
          <select
            className="input"
            value={courseUnitId}
            onChange={(event) => setCourseUnitId(event.target.value)}
          >
            {courseUnits.map((courseUnit) => (
              <option key={courseUnit.courseUnitId} value={courseUnit.courseUnitId}>
                {courseUnit.courseUnitName} ({courseUnit.courseUnitCode})
              </option>
            ))}
          </select>
        </Field>
        <Field label="Atividade" error={fieldErrors.activityName}>
          <input
            className={`input ${fieldErrors.activityName ? 'input--invalid' : ''}`}
            placeholder="Ex.: Trabalho Prático 1"
            maxLength={120}
            value={activityName}
            onChange={(event) => setActivityName(event.target.value)}
          />
        </Field>
        {error && <Alert type="danger">{error}</Alert>}
        <div className="form-actions">
          <button type="submit" className="button button--primary" disabled={saving}>
            {saving ? 'A criar…' : 'Criar contexto →'}
          </button>
        </div>
      </form>
    </Card>
  );
}
