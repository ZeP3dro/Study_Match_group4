import { Link } from 'react-router-dom';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import useLoader from '../../hooks/useLoader';
import { getMyCourseUnits } from '../../services/teachingService';

/**
 * UC07: the course units assigned to the teacher in the current academic year.
 */
export default function MyCourseUnitsPage() {
  const { data, error, loading } = useLoader(getMyCourseUnits);

  if (loading) return <Loading />;
  if (error) return <Alert type="danger">{error}</Alert>;

  return (
    <div className="page">
      <PageHeader
        title="As minhas unidades curriculares"
        subtitle="Unidades curriculares que te foram atribuídas neste ano letivo."
      />
      <div className="area-cards">
        {data.map((courseUnit) => (
          <Card key={courseUnit.courseUnitId} title={courseUnit.courseUnitName}>
            <span className="small muted">
              {courseUnit.courseUnitCode} · {courseUnit.curricularYear}.º ano ·{' '}
              {courseUnit.semester}.º semestre · {courseUnit.academicYear}
            </span>
            <span className="pill">{courseUnit.knowledgeAreaName || 'Sem área de conhecimento'}</span>
            <Link to={`/teacher/course-units/${courseUnit.courseUnitId}`}>Estudantes e notas →</Link>
            <Link to="/teacher/contexts">Formar grupos →</Link>
          </Card>
        ))}
      </div>
      {data.length === 0 && (
        <p className="empty">
          Ainda não tens unidades curriculares atribuídas. Fala com a administração académica.
        </p>
      )}
    </div>
  );
}
