import axios from 'axios';

// Configuración del cliente HTTP
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    Accept: 'application/json',
  },
});

// Token de la sesión actual
let token = null;

// Actualizar el token de autenticación
export function setToken(nuevoToken) {
  token = nuevoToken;
}

// Añadir el token JWT a las peticiones protegidas
api.interceptors.request.use((config) => {
  const esPublica =
    config.url === '/auth/login' ||
    (config.url === '/convocatorias' && config.method === 'get');

  if (token && !esPublica) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

// Obtener el listado de convocatorias
export async function getConvocatorias() {
  const response = await api.get('/convocatorias');

  return response.data;
}

// Crear una nueva convocatoria
export async function crearConvocatoria(datos) {
  const response = await api.post('/convocatorias', datos);

  return response.data;
}

// Consultar los registros de auditoría
export async function getLogsAuditoria() {
  const response = await api.get('/audit/logs');

  return response.data;
}

export default api;