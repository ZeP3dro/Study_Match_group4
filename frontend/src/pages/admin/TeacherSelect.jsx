import { assignTeacher, removeTeacher } from '../../services/teachingService';

/**
 * UC07: chooses the teacher of one course unit for the current academic year.
 */
export default function TeacherSelect({ courseUnit, teachers, assignment, onChanged, onError }) {
  // Só docentes com conta ativa podem ser escolhidos.
  const activeTeachers = teachers.filter((teacher) => teacher.active);

  async function handleChange(event) {
    const teacherId = event.target.value;
    onError('');
    try {
      if (teacherId === '') {
        await removeTeacher(courseUnit.id);
      } else {
        await assignTeacher(courseUnit.id, Number(teacherId));
      }
      onChanged();
    } catch (error) {
      onError(error.message);
    }
  }

  return (
    <select
      className="input"
      aria-label={`Docente de ${courseUnit.name}`}
      value={assignment?.teacherId ?? ''}
      onChange={handleChange}
    >
      <option value="">Sem docente</option>
      {activeTeachers.map((teacher) => (
        <option key={teacher.id} value={teacher.id}>
          {teacher.name}
        </option>
      ))}
    </select>
  );
}
