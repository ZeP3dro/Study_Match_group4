import { api } from './api';

// UC07: docentes atribuídos às unidades curriculares no ano letivo atual.
export const getTeachingAssignments = () => api.get('/teaching-assignments');
export const getMyCourseUnits = () => api.get('/teaching-assignments/mine');

// UC09: estudantes inscritos numa UC do docente e lançamento de notas.
export const getCourseUnitStudents = (courseUnitId) =>
  api.get(`/teaching-assignments/mine/course-units/${courseUnitId}/enrolments`);
export const recordTeacherGrade = (courseUnitId, enrolmentId, grade, correction) =>
  api.put(`/teaching-assignments/mine/course-units/${courseUnitId}/enrolments/${enrolmentId}/grade`, {
    grade,
    correction
  });

export const assignTeacher = (courseUnitId, teacherId) =>
  api.put(`/teaching-assignments/course-units/${courseUnitId}`, { teacherId });
export const removeTeacher = (courseUnitId) =>
  api.delete(`/teaching-assignments/course-units/${courseUnitId}`);
