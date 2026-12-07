import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import GroupCard from '../../components/GroupCard';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import useLoader from '../../hooks/useLoader';
import {
  generateGroups,
  getContext,
  getGroups,
  publishGroups
} from '../../services/groupingService';
import GroupExplanation from './GroupExplanation';
import ReviewPeriodCard from './ReviewPeriodCard';
import { formatDateTime, formatGrade, GROUPING_STATUS_LABELS } from '../../utils/format';

/**
 * UC18: the teacher generates the groups of a context, sees them and can generate them again.
 * UC19: the teacher reviews the averages and publishes the groups.
 * UC21: the teacher sees why the students were grouped this way.
 * UC22: after publishing, the teacher defines the peer-review period.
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
  const isPublished = context.status === 'PUBLISHED';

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

  async function handlePublish() {
    setActionError('');
    setWorking(true);
    try {
      await publishGroups(contextId);
      reload();
    } catch (publishError) {
      setActionError(publishError.message);
    } finally {
      setWorking(false);
    }
  }

  return (
    <div className="page">
      <PageHeader
        title={titleFor(context.status)}
        subtitle={`${context.courseUnitName} · ${context.activityName} · ${context.eligibleStudents.length} estudantes · Área: ${context.knowledgeAreaName}`}
        actions={<Link to="/teacher/contexts">← Voltar aos contextos</Link>}
      />

      {actionError && <Alert type="danger">{actionError}</Alert>}

      {hasGroups && (
        <div className="stat-cards">
          <Card>
            <span className="small muted">Média da turma</span>
            <strong className="stat">{formatGrade(generated.classAverage)} / 20</strong>
            <span className="small muted">
              Pontuação média dos {context.eligibleStudents.length} estudantes elegíveis
            </span>
          </Card>
          <Card>
            <span className="small muted">Tamanho dos grupos</span>
            <strong className="stat">{sizesOf(generated.groups)} membros</strong>
            <span className="small muted">{generated.groups.length} grupos</span>
          </Card>
          <Card>
            <span className="small muted">Estado</span>
            <strong className="stat">{GROUPING_STATUS_LABELS[context.status]}</strong>
            <span className="small muted">
              {isPublished ? 'Visíveis para os estudantes' : 'Visíveis apenas ao docente'}
            </span>
          </Card>
        </div>
      )}

      <Card title={actionsTitleFor(context.status)}>
        {hasGroups && (
          <p className="small muted">
            {generated.groups.length} grupos gerados em {formatDateTime(generated.generatedAt)}.
          </p>
        )}
        <div className="form-actions">
          {context.status === 'PROPOSED' && (
            <button
              type="button"
              className="button button--primary"
              disabled={working}
              onClick={handlePublish}
            >
              Publicar os {generated.groups.length} grupos →
            </button>
          )}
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

      {isPublished && (
        <ReviewPeriodCard context={context} onChange={reload} onError={setActionError} />
      )}

      {hasGroups && <GroupExplanation explanation={generated.explanation} />}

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

function actionsTitleFor(status) {
  if (status === 'PUBLISHED') return 'Grupos publicados';
  if (status === 'PROPOSED') return 'Rever e publicar';
  return 'Gerar grupos';
}

function titleFor(status) {
  if (status === 'PUBLISHED') return 'Prontos para colaborar.';
  if (status === 'PROPOSED') return 'Uma proposta equilibrada.';
  return 'Pronto para gerar os grupos.';
}

/** Shows 4 when every group has the same size and 4 ou 5 when the sizes differ. */
function sizesOf(groups) {
  const sizes = [...new Set(groups.map((group) => group.members.length))].sort();
  return sizes.join(' ou ');
}

function confirmationMessageFor(status) {
  if (status === 'PUBLISHED') {
    return 'Os grupos já foram publicados e os estudantes já os podem ver. Queres mesmo substituí-los por uma nova proposta?';
  }
  return 'Já existe uma proposta de grupos. Queres substituí-la por uma nova?';
}
