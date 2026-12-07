import { api } from './api';

// UC17: contextos de agrupamento do docente.
export const getContexts = () => api.get('/grouping-contexts');
export const getContext = (contextId) => api.get(`/grouping-contexts/${contextId}`);
export const createContext = (form) => api.post('/grouping-contexts', form);

// UC18: gerar e consultar os grupos de um contexto.
export const getGroups = (contextId) => api.get(`/grouping-contexts/${contextId}/groups`);
export const generateGroups = (contextId, replaceExisting = false) =>
  api.post(`/grouping-contexts/${contextId}/groups?replaceExisting=${replaceExisting}`);

// UC19: publicar os grupos propostos.
export const publishGroups = (contextId) => api.post(`/grouping-contexts/${contextId}/publish`);

// UC20: grupos publicados do estudante autenticado.
export const getMyGroups = () => api.get('/my-groups');

// UC22: período de avaliação entre colegas, definido pelo docente.
export const scheduleReviewPeriod = (contextId, activityEndDate, reviewPeriodEnd) =>
  api.put(`/grouping-contexts/${contextId}/review-period`, { activityEndDate, reviewPeriodEnd });

// UC22: o estudante avalia os colegas e o grupo.
export const getMyGroup = (contextId) => api.get(`/my-groups/${contextId}`);
export const getMyReviews = (contextId) => api.get(`/my-groups/${contextId}/reviews`);
export const reviewColleague = (contextId, studentId, review) =>
  api.put(`/my-groups/${contextId}/reviews/${studentId}`, review);
export const rateGroup = (contextId, rating) =>
  api.put(`/my-groups/${contextId}/group-rating`, { rating });
