import Avatar from './Avatar';
import Card from './Card';
import { formatGrade, SOURCE_LABELS } from '../utils/format';

/**
 * One generated group as the teacher sees it: members with their score and its source.
 */
export default function GroupCard({ group }) {
  return (
    <Card title={`Grupo ${String(group.number).padStart(2, '0')}`}>
      <ul className="member-list">
        {group.members.map((member) => (
          <li key={member.studentId} className="member">
            <Avatar name={member.name} />
            <div>
              <div>{member.name}</div>
              <div className="small muted">
                {formatGrade(member.score)} · {SOURCE_LABELS[member.scoreSource]}
              </div>
            </div>
          </li>
        ))}
      </ul>
    </Card>
  );
}
