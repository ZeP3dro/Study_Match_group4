/**
 * Formatting helpers shared by the pages. Numbers use the Portuguese format (16,8).
 */
export function formatGrade(value, decimals = 1) {
  if (value === null || value === undefined) {
    return '—';
  }
  return Number(value).toLocaleString('pt-PT', {
    minimumFractionDigits: decimals,
    maximumFractionDigits: decimals
  });
}

/** Difference to the class average with its sign, e.g. +0,2 or -0,1. */
export function formatDifference(value) {
  const sign = Number(value) > 0 ? '+' : '';
  return sign + formatGrade(value);
}

/** Shows 17 instead of 17,0, but keeps 16,5. */
export function formatNumber(value) {
  if (value === null || value === undefined) {
    return '—';
  }
  return Number(value).toLocaleString('pt-PT', { maximumFractionDigits: 2 });
}

export function initialsOf(name = '') {
  const parts = name.trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) return '?';
  const first = parts[0][0];
  const last = parts.length > 1 ? parts[parts.length - 1][0] : '';
  return (first + last).toUpperCase();
}

export const ROLE_LABELS = {
  STUDENT: 'Estudante',
  TEACHER: 'Docente',
  ACADEMIC_ADMINISTRATOR: 'Administração académica'
};

export const SOURCE_LABELS = {
  AREA_AVERAGE: 'Média da área',
  UNIVERSITY_AVERAGE: 'Estimativa · média global',
  ENTRY_GRADE: 'Estimativa · nota de ingresso'
};

/** The 1st semester runs from September to January. */
export function currentSemesterLabel(date = new Date()) {
  const month = date.getMonth() + 1;
  return month >= 9 || month === 1 ? '1.º semestre' : '2.º semestre';
}

export function currentAcademicYearLabel(date = new Date()) {
  const startYear = date.getMonth() + 1 >= 9 ? date.getFullYear() : date.getFullYear() - 1;
  return `${startYear} / ${startYear + 1}`;
}

export const GROUPING_STATUS_LABELS = {
  NOT_GENERATED: 'Sem grupos',
  PROPOSED: 'Propostos',
  PUBLISHED: 'Publicados'
};

/** Shows a date and time sent by the API, e.g. 02/12/2026, 15:40. */
export function formatDateTime(value) {
  if (!value) {
    return '—';
  }
  return new Date(value).toLocaleString('pt-PT', { dateStyle: 'short', timeStyle: 'short' });
}

export const STATUS_LABELS = {
  ACTIVE: 'Ativo',
  SUSPENDED: 'Suspenso',
  GRADUATED: 'Diplomado',
  DROPPED_OUT: 'Abandonou'
};

/** Shows a date sent by the API (2026-12-06) as 06/12/2026. */
export function formatDate(value) {
  if (!value) {
    return '—';
  }
  return new Date(value).toLocaleDateString('pt-PT');
}

// UC22: the four criteria of a peer review.
export const REVIEW_CRITERIA = [
  { key: 'commitment', label: 'Empenho' },
  { key: 'knowledge', label: 'Conhecimento' },
  { key: 'communication', label: 'Comunicação' },
  { key: 'reliability', label: 'Cumprimento de prazos' }
];
