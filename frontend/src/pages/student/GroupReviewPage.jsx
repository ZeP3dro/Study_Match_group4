import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import RatingSelect from '../../components/RatingSelect';
import useLoader from '../../hooks/useLoader';
import { getMyGroup, getMyReviews, rateGroup } from '../../services/groupingService';
import { formatDate } from '../../utils/format';
import ColleagueReviewForm from './ColleagueReviewForm';

/**
 * UC22: the student reviews the other members of the group and rates the group.
 * The reviews are anonymous and can be edited until the review period ends.
 */
export default function GroupReviewPage() {
  const { contextId } = useParams();
  const { data, error, loading } = useLoader(
    () => Promise.all([getMyGroup(contextId), getMyReviews(contextId)]),
    [contextId]
  );
  const [actionError, setActionError] = useState('');
  const [groupRating, setGroupRating] = useState(null);

  if (loading) return <Loading />;
  if (error) return <Alert type="danger">{error}</Alert>;

  const [group, mine] = data;
  const colleagues = group.members.filter((member) => !member.me);
  const currentGroupRating = groupRating ?? mine.myGroupRating ?? '';

  async function handleGroupRating(value) {
    setActionError('');
    try {
      await rateGroup(contextId, Number(value));
      setGroupRating(value);
    } catch (ratingError) {
      setActionError(ratingError.message);
    }
  }

  return (
    <div className="page">
      <PageHeader
        title="Avaliar o grupo"
        subtitle={`${group.courseUnitName} · ${group.activityName} · Grupo ${group.groupNumber}`}
        actions={<Link to="/my-groups">← Voltar aos grupos</Link>}
      />

      {actionError && <Alert type="danger">{actionError}</Alert>}

      {group.reviewState !== 'OPEN' ? (
        <Alert type="warning">{closedMessageFor(group.reviewState)}</Alert>
      ) : (
        <>
          <p className="small muted">
            As avaliações são anónimas. Podes alterá-las até {formatDate(group.reviewPeriodEnd)}.
          </p>
          {colleagues.map((colleague) => (
            <Card key={colleague.studentId} title={colleague.name}>
              <ColleagueReviewForm
                contextId={contextId}
                colleague={colleague}
                review={mine.reviews.find((review) => review.studentId === colleague.studentId)}
                onError={setActionError}
              />
            </Card>
          ))}
          <Card title="Avaliação global do grupo">
            <div className="form-actions">
              <RatingSelect
                label="Avaliação global do grupo"
                value={currentGroupRating}
                onChange={handleGroupRating}
              />
              {currentGroupRating !== '' && <span className="badge">Guardada</span>}
            </div>
          </Card>
        </>
      )}
    </div>
  );
}

function closedMessageFor(reviewState) {
  if (reviewState === 'CLOSED') return 'O período de avaliação terminou.';
  if (reviewState === 'NOT_STARTED') return 'A avaliação abre quando a atividade terminar.';
  return 'O docente ainda não definiu o período de avaliação.';
}
