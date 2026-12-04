import { Link, useNavigate } from 'react-router-dom';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import ContextForm from './ContextForm';
import useLoader from '../../hooks/useLoader';
import { getContexts } from '../../services/groupingService';
import { getMyCourseUnits } from '../../services/teachingService';
import { GROUPING_STATUS_LABELS } from '../../utils/format';

/**
 * UC17: the teacher's grouping contexts, by course unit, and the form to create a new one.
 */
export default function ContextsPage() {
  const navigate = useNavigate();
  const { data, error, loading } = useLoader(() => Promise.all([getMyCourseUnits(), getContexts()]));

  if (loading) return <Loading />;
  if (error) return <Alert type="danger">{error}</Alert>;

  const [courseUnits, contexts] = data;

  return (
    <div className="page">
      <PageHeader
        title="Vamos formar os próximos grupos."
        subtitle="1. Definir contexto / 2. Gerar proposta / 3. Rever e publicar"
      />
      <div className="grid-2">
        <ContextForm
          courseUnits={courseUnits}
          onCreated={(context) => navigate(`/teacher/contexts/${context.id}`)}
        />
        <Card title="Conhecimento com contexto.">
          <p className="small muted">A pontuação de cada estudante segue esta ordem:</p>
          <ol className="small">
            <li>Média da área</li>
            <li>Média global</li>
            <li>Nota de ingresso ÷ 10</li>
          </ol>
        </Card>
      </div>

      {courseUnits.map((courseUnit) => {
        const unitContexts = contexts.filter(
          (context) => context.courseUnitId === courseUnit.courseUnitId
        );
        return (
          <Card
            key={courseUnit.courseUnitId}
            title={courseUnit.courseUnitName}
            subtitle={courseUnit.knowledgeAreaName || 'Sem área de conhecimento'}
          >
            {unitContexts.length === 0 && (
              <p className="empty">Ainda não há contextos nesta unidade curricular.</p>
            )}
            {unitContexts.map((context) => (
              <div key={context.id} className="context-row">
                <div>
                  <strong>{context.activityName}</strong>
                  <div className="small muted">
                    {context.academicYear} · {context.eligibleStudents.length} estudantes elegíveis
                  </div>
                </div>
                <span className="badge">{GROUPING_STATUS_LABELS[context.status]}</span>
                <Link to={`/teacher/contexts/${context.id}`}>Abrir →</Link>
              </div>
            ))}
          </Card>
        );
      })}
    </div>
  );
}
