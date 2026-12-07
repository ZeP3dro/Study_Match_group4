import { formatGrade, REVIEW_CRITERIA } from '../utils/format';

/**
 * UC14 / UC20: the peer reviews a student received. They are anonymous, and the ratings and
 * comments only appear with at least 3 reviews.
 */
export default function PeerFeedback({ feedback }) {
  if (!feedback.enoughReviews) {
    return (
      <p className="small muted">
        {feedback.reviewsCount} de 3 avaliações recebidas. As notas aparecem com pelo menos 3
        avaliações, depois de o período de avaliação fechar.
      </p>
    );
  }
  return (
    <>
      <dl className="detail-list">
        {REVIEW_CRITERIA.map((criterion) => (
          <div key={criterion.key}>
            <dt>{criterion.label}</dt>
            <dd>{formatGrade(feedback[criterion.key])} / 5</dd>
          </div>
        ))}
      </dl>
      <span className="small muted">{feedback.reviewsCount} avaliações anónimas</span>
      {feedback.comments.length > 0 && (
        <ul className="small">
          {feedback.comments.map((comment, index) => (
            <li key={index}>“{comment}”</li>
          ))}
        </ul>
      )}
    </>
  );
}
