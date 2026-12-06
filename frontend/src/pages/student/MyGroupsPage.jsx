import { Link } from 'react-router-dom';
import Alert from '../../components/Alert';
import Avatar from '../../components/Avatar';
import Card from '../../components/Card';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import PeerFeedback from '../../components/PeerFeedback';
import useLoader from '../../hooks/useLoader';
import { getMyGroups } from '../../services/groupingService';
import { formatDate, formatGrade } from '../../utils/format';

/**
 * UC20: the student sees their published groups and the names of the other members.
 * Grades, scores and averages of the colleagues are never shown.
 * UC21: each group also explains the area used and how the groups were balanced.
 * UC22: the student reviews the colleagues and, after the period closes, sees the results.
 */
export default function MyGroupsPage() {
  const { data, error, loading } = useLoader(getMyGroups);

  if (loading) return <Loading />;
  if (error) return <Alert type="danger">{error}</Alert>;

  return (
    <div className="page">
      <PageHeader
        title="Os teus grupos"
        subtitle="As equipas com quem vais transformar conhecimento em projetos."
      />
      {data.length === 0 && (
        <Card title="Ainda sem grupos publicados">
          <p className="small muted">
            O teu grupo aparece aqui quando o docente publicar os grupos de uma atividade.
          </p>
        </Card>
      )}
      <div className="area-cards">
        {data.map((group) => (
          <Card
            key={group.contextId}
            title={`Grupo ${String(group.groupNumber).padStart(2, '0')}`}
            subtitle={`${group.courseUnitName} · ${group.activityName}`}
          >
            <div>
              <span className="badge">Publicado</span>
            </div>
            <ul className="member-list">
              {group.members.map((member) => (
                <li key={member.studentId} className="member">
                  <Avatar name={member.name} />
                  <div>
                    <div>{member.name}</div>
                    {member.me && <div className="small muted">Tu</div>}
                  </div>
                </li>
              ))}
            </ul>
            <hr className="divider" />
            <strong>Porque estamos juntos?</strong>
            <span className="small muted">Área: {group.knowledgeAreaName}</span>
            <div>
              <span className={`badge ${group.balanced ? '' : 'badge--warning'}`}>
                {group.balanced ? 'Grupos equilibrados' : 'Grupos pouco equilibrados'}
              </span>
            </div>
            {group.reviewState === 'OPEN' && (
              <>
                <hr className="divider" />
                <Link className="button button--primary" to={`/my-groups/${group.contextId}/review`}>
                  Avaliar colegas →
                </Link>
                <span className="small muted">Até {formatDate(group.reviewPeriodEnd)}</span>
              </>
            )}
            {group.reviewState === 'CLOSED' && (
              <>
                <hr className="divider" />
                <strong>O que os colegas disseram</strong>
                <PeerFeedback feedback={group.feedback} />
                {group.groupRating !== null && (
                  <span className="small muted">
                    Avaliação global do grupo: {formatGrade(group.groupRating)} / 5
                  </span>
                )}
              </>
            )}
          </Card>
        ))}
      </div>
    </div>
  );
}
