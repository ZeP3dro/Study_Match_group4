import Alert from '../../components/Alert';
import Card from '../../components/Card';
import { formatGrade } from '../../utils/format';

/**
 * UC21 (team feature): explains to the teacher why the students were grouped this way.
 */
export default function GroupExplanation({ explanation }) {
  return (
    <Card title="Porque estes grupos?" subtitle={`Área utilizada: ${explanation.knowledgeAreaName}`}>
      <Alert type={explanation.balanced ? 'success' : 'warning'}>
        {explanation.balanced
          ? `Grupos equilibrados: a maior diferença para a média da turma é de ${formatGrade(explanation.largestDifference, 2)} valores.`
          : `Atenção: há um grupo a ${formatGrade(explanation.largestDifference, 2)} valores da média da turma.`}
      </Alert>
      <div className="detail-list">
        <strong>De onde vêm as pontuações</strong>
        <span>{explanation.studentsWithAreaAverage} estudantes · média da área</span>
        <span>{explanation.studentsWithUniversityAverage} estudantes · média global</span>
        <span>{explanation.studentsWithEntryGrade} estudantes · nota de ingresso ÷ 10</span>
      </div>
    </Card>
  );
}
