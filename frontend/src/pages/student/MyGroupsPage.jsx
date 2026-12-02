import Alert from '../../components/Alert';
import Avatar from '../../components/Avatar';
import Card from '../../components/Card';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import useLoader from '../../hooks/useLoader';
import { getMyGroups } from '../../services/groupingService';

/**
 * UC20: the student sees their published groups and the names of the other members.
 * Grades, scores and averages of the colleagues are never shown.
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
                <li key={member.name} className="member">
                  <Avatar name={member.name} />
                  <div>
                    <div>{member.name}</div>
                    {member.me && <div className="small muted">Tu</div>}
                  </div>
                </li>
              ))}
            </ul>
          </Card>
        ))}
      </div>
      <p className="small muted">
        As notas académicas de cada colega são privadas. Aqui só aparecem os nomes dos membros do
        teu grupo.
      </p>
    </div>
  );
}
