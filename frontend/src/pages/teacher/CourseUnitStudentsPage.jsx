import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Alert from '../../components/Alert';
import Card from '../../components/Card';
import Loading from '../../components/Loading';
import PageHeader from '../../components/PageHeader';
import TeacherGradeForm from './TeacherGradeForm';
import useLoader from '../../hooks/useLoader';
import { getCourseUnitStudents, getMyCourseUnits } from '../../services/teachingService';
import { formatGrade } from '../../utils/format';

/**
 * UC09 and UC14: the students enrolled this year in one of the teacher's course units,
 * with their grades and a link to each profile.
 */
export default function CourseUnitStudentsPage() {
  const { courseUnitId } = useParams();
  const { data, error, loading, reload } = useLoader(
    () => Promise.all([getMyCourseUnits(), getCourseUnitStudents(courseUnitId)]),
    [courseUnitId]
  );
  const [actionError, setActionError] = useState('');

  if (loading && !data) return <Loading />;
  if (error) return <Alert type="danger">{error}</Alert>;

  const [courseUnits, students] = data;
  const courseUnit = courseUnits.find((item) => item.courseUnitId === Number(courseUnitId));

  return (
    <div className="page">
      <PageHeader
        title={courseUnit ? courseUnit.courseUnitName : 'Unidade curricular'}
        subtitle={`${students.length} estudantes inscritos neste ano letivo`}
        actions={<Link to="/teacher/course-units">← Voltar às minhas UC</Link>}
      />
      {actionError && <Alert type="danger">{actionError}</Alert>}
      <Card title="Estudantes e notas">
        {students.length === 0 ? (
          <p className="empty">Ainda não há estudantes inscritos.</p>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Estudante</th>
                  <th>Nota atual</th>
                  <th>Lançar nota</th>
                </tr>
              </thead>
              <tbody>
                {students.map((enrolment) => (
                  <tr key={enrolment.enrolmentId}>
                    <td>
                      {enrolment.studentName}
                      <div className="small muted">N.º {enrolment.studentNumber}</div>
                    </td>
                    <td>{formatGrade(enrolment.grade)}</td>
                    <td>
                      <TeacherGradeForm
                        key={`${enrolment.enrolmentId}-${enrolment.grade}`}
                        courseUnitId={courseUnitId}
                        enrolment={enrolment}
                        onChange={reload}
                        onError={setActionError}
                      />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
}
