import api from './api';

// Presentar un nuevo expediente
export async function crearExpediente(
  convocatoriaId,
  resumen,
  importeOfertado
) {
  const response = await api.post('/expedientes', {
    convocatoriaId,
    resumen,
    importeOfertado,
  });

  return response.data;
}

// Consultar los expedientes del cliente autenticado
export async function getMisExpedientes() {
  const response = await api.get('/expedientes/mios');

  return response.data;
}

// Consultar todos los expedientes
export async function getExpedientes() {
  const response = await api.get('/expedientes');

  return response.data;
}

// Modificar el estado de un expediente
export async function cambiarEstadoExpediente(id, estado) {
  const response = await api.patch(
    `/expedientes/${id}/estado`,
    { estado }
  );

  return response.data;
}