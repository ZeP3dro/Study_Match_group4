import { api } from './api';

// UC07: docentes atribuídos às unidades curriculares no ano letivo atual.
export const getTeachingAssignments = () => api.get('/teaching-assignments');
export const getMyCourseUnits = () => api.get('/teaching-assignments/mine');
export const assignTeacher = (courseUnitId, teacherId) =>
  api.put(`/teaching-assignments/course-units/${courseUnitId}`, { teacherId });
export const removeTeacher = (courseUnitId) =>
  api.delete(`/teaching-assignments/course-units/${courseUnitId}`);
