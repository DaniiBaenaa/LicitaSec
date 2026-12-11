
import axios from 'axios';

// Configuración del cliente HTTP
const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    Accept: 'application/json',
  },
});

// Obtener el listado de convocatorias
export async function getConvocatorias() {
  const response = await api.get('/convocatorias');
  return response.data;
}

export default api;
