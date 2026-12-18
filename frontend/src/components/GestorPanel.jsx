import { useEffect, useState } from 'react';
import {
  getExpedientes,
  cambiarEstadoExpediente,
} from '../services/expedienteService';
import { getMensajeError } from '../services/authService';

// Transiciones de estado permitidas
const transiciones = {
  PRESENTADO: ['EN_EVALUACION'],
  EN_EVALUACION: ['ADJUDICADO', 'DENEGADO'],
  ADJUDICADO: [],
  DENEGADO: [],
};

function GestorPanel({ convocatorias }) {
  const [expedientes, setExpedientes] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [procesando, setProcesando] = useState(null);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  // Obtener todos los expedientes
  async function cargarExpedientes() {
    setCargando(true);
    setError('');

    try {
      const datos = await getExpedientes();

      if (!Array.isArray(datos)) {
        throw new Error('Respuesta inesperada');
      }

      setExpedientes(datos);
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    cargarExpedientes();
  }, []);

  // Cambiar el estado de un expediente
  async function modificarEstado(id, nuevoEstado) {
    setError('');
    setMensaje('');
    setProcesando(id);

    try {
      await cambiarEstadoExpediente(id, nuevoEstado);

      setMensaje(
        `Expediente ${id} actualizado correctamente.`
      );

      await cargarExpedientes();
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setProcesando(null);
    }
  }

  // Obtener el título de la convocatoria
  function getTituloConvocatoria(id) {
    const convocatoria = convocatorias.find(
      (item) => item.id === id
    );

    return convocatoria
      ? convocatoria.titulo
      : `Convocatoria ${id}`;
  }

  // Formatear los importes en euros
  function formatearImporte(valor) {
    return new Intl.NumberFormat('es-ES', {
      style: 'currency',
      currency: 'EUR',
    }).format(valor);
  }

  // Mostrar los nombres de las acciones disponibles
  function getNombreAccion(estado) {
    switch (estado) {
      case 'EN_EVALUACION':
        return 'Iniciar evaluación';
      case 'ADJUDICADO':
        return 'Adjudicar';
      case 'DENEGADO':
        return 'Denegar';
      default:
        return estado;
    }
  }

  return (
    <section className="panel">
      <h2 className="page-title">
        Área del gestor
      </h2>

      <p className="subtitle">
        Consulta los expedientes presentados y gestiona
        su proceso de evaluación.
      </p>

      <div className="panel-card">
        <div className="toolbar">
          <h3>Bandeja de expedientes</h3>

          <button
            onClick={cargarExpedientes}
            disabled={cargando || procesando !== null}
          >
            Actualizar
          </button>
        </div>

        {mensaje && (
          <div className="success" role="status">
            {mensaje}
          </div>
        )}

        {error && (
          <div className="error" role="alert">
            {error}
          </div>
        )}

        {cargando && (
          <p role="status">
            Cargando expedientes...
          </p>
        )}

        {!cargando && !error &&
          expedientes.length === 0 && (
            <p>No hay expedientes disponibles.</p>
          )}

        {!cargando && expedientes.length > 0 && (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Empresa</th>
                  <th>Convocatoria</th>
                  <th>Resumen</th>
                  <th>Importe</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>

              <tbody>
                {expedientes.map((expediente) => (
                  <tr key={expediente.id}>
                    <td>{expediente.id}</td>

                    <td>
                      Empresa {expediente.empresa_id}
                    </td>

                    <td>
                      {getTituloConvocatoria(
                        expediente.convocatoria_id
                      )}
                    </td>

                    <td>{expediente.resumen}</td>

                    <td>
                      {formatearImporte(
                        expediente.importe_ofertado
                      )}
                    </td>

                    <td>
                      <span
                        className={`estado ${expediente.estado.toLowerCase()}`}
                      >
                        {expediente.estado.replaceAll('_', ' ')}
                      </span>
                    </td>

                    <td>
                      <div className="acciones">
                        {(transiciones[expediente.estado] || [])
                          .map((estado) => (
                            <button
                              key={estado}
                              className={
                                estado === 'DENEGADO'
                                  ? 'danger-button'
                                  : 'primary-button'
                              }
                              disabled={procesando !== null}
                              onClick={() =>
                                modificarEstado(
                                  expediente.id,
                                  estado
                                )
                              }
                            >
                              {procesando === expediente.id
                                ? 'Procesando...'
                                : getNombreAccion(estado)}
                            </button>
                          ))}

                        {(transiciones[expediente.estado] || [])
                          .length === 0 && (
                            <span className="sin-acciones">
                              Finalizado
                            </span>
                          )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </section>
  );
}

export default GestorPanel;