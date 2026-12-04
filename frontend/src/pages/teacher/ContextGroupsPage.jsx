import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import GroupCard from '../../components/GroupCard';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import useLoader from '../../hooks/useLoader';
import { generateGroups, getContext, getGroups } from '../../services/groupingService';
import { formatDateTime, GROUPING_STATUS_LABELS } from '../../utils/format';

/**
 * UC18: the teacher generates the groups of a context, sees them and can generate them again.
 */
export default function ContextGroupsPage() {
  const { contextId } = useParams();
  const { data, error, loading, reload } = useLoader(
    () => Promise.all([getContext(contextId), getGroups(contextId)]),
    [contextId]
  );
  const [actionError, setActionError] = useState('');
  const [working, setWorking] = useState(false);

  if (loading && !data) return <Loading />;
  if (error) return <Alert type="danger">{error}</Alert>;

  const [context, generated] = data;
  const hasGroups = generated.groups.length > 0;

  async function handleGenerate() {
    // Pede confirmação antes de substituir grupos que já existem.
    if (hasGroups && !window.confirm(confirmationMessageFor(context.status))) {
      return;
    }
    setActionError('');
    setWorking(true);
    try {
      await generateGroups(contextId, hasGroups);
      reload();
    } catch (generateError) {
      setActionError(generateError.message);
    } finally {
      setWorking(false);
    }
  }

  return (
    <div className="page">
      <PageHeader
        title={hasGroups ? 'Uma proposta equilibrada.' : 'Pronto para gerar os grupos.'}
        subtitle={`${context.courseUnitName} · ${context.activityName} · ${context.eligibleStudents.length} estudantes · Área: ${context.knowledgeAreaName}`}
        actions={<Link to="/teacher/contexts">← Voltar aos contextos</Link>}
      />

      {actionError && <Alert type="danger">{actionError}</Alert>}

      <Card title={GROUPING_STATUS_LABELS[context.status]}>
        <p className="small muted">
          {hasGroups
            ? `${generated.groups.length} grupos gerados em ${formatDateTime(generated.generatedAt)}.`
            : 'Os membros são escolhidos automaticamente. O sistema forma grupos de 4 ou 5 estudantes sempre que for possível.'}
        </p>
        <div className="form-actions">
          <button
            type="button"
            className={`button ${hasGroups ? '' : 'button--primary'}`}
            disabled={working}
            onClick={handleGenerate}
          >
            {working ? 'A gerar…' : hasGroups ? 'Gerar novamente' : 'Gerar proposta de grupos →'}
          </button>
        </div>
      </Card>

      {hasGroups ? (
        <div className="area-cards">
          {generated.groups.map((group) => (
            <GroupCard key={group.number} group={group} />
          ))}
        </div>
      ) : (
        <Card title="Estudantes elegíveis">
          <ul className="small">
            {context.eligibleStudents.map((student) => (
              <li key={student.id}>
                {student.name} · N.º {student.number}
              </li>
            ))}
          </ul>
        </Card>
      )}
    </div>
  );
}

function confirmationMessageFor(status) {
  if (status === 'PUBLISHED') {
    return 'Os grupos já foram publicados e os estudantes já os podem ver. Queres mesmo substituí-los por uma nova proposta?';
  }
  return 'Já existe uma proposta de grupos. Queres substituí-la por uma nova?';
}
