import { useEffect, useState } from 'react';
import {
  getExpedientes,
  cambiarEstadoExpediente,
} from '../services/expedienteService';
import {
  descargarDocumento,
  getDocumentosExpediente,
} from '../services/documentoService';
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

  // Documentos por expediente
  const [expedienteAbiertoId, setExpedienteAbiertoId] = useState(null);
  const [documentosPorExp, setDocumentosPorExp] = useState({});
  const [cargandoDocsId, setCargandoDocsId] = useState(null);
  const [descargandoId, setDescargandoId] = useState(null);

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

      setMensaje(`Expediente ${id} actualizado correctamente.`);

      await cargarExpedientes();
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setProcesando(null);
    }
  }

  async function alternarDocumentos(expedienteId) {
    setError('');
    if (expedienteAbiertoId === expedienteId) {
      setExpedienteAbiertoId(null);
      return;
    }
    setExpedienteAbiertoId(expedienteId);
    setCargandoDocsId(expedienteId);
    try {
      const docs = await getDocumentosExpediente(expedienteId);
      setDocumentosPorExp((prev) => ({
        ...prev,
        [expedienteId]: Array.isArray(docs) ? docs : [],
      }));
    } catch (err) {
      setError(getMensajeError(err));
    } finally {
      setCargandoDocsId(null);
    }
  }

  async function manejarDescarga(doc) {
    setError('');
    setDescargandoId(doc.id);
    try {
      await descargarDocumento(doc.id, doc.nombre_original);
    } catch (err) {
      setError(getMensajeError(err));
    } finally {
      setDescargandoId(null);
    }
  }

  function formatearTamano(bytes) {
    if (!bytes && bytes !== 0) return '-';
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
  }

  // Obtener el título de la convocatoria
  function getTituloConvocatoria(id) {
    const convocatoria = convocatorias.find((item) => item.id === id);
    return convocatoria ? convocatoria.titulo : `Convocatoria ${id}`;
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
      <h2 className="page-title">Área del gestor</h2>

      <p className="subtitle">
        Consulta los expedientes presentados, revisa sus documentos y gestiona su proceso de evaluación.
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

        {cargando && <p role="status">Cargando expedientes...</p>}

        {!cargando && !error && expedientes.length === 0 && (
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
                  <th>Documentos</th>
                  <th>Acciones</th>
                </tr>
              </thead>

              <tbody>
                {expedientes.map((expediente) => (
                  <>
                    <tr key={expediente.id}>
                      <td>{expediente.id}</td>
                      <td>Empresa {expediente.empresa_id}</td>
                      <td>{getTituloConvocatoria(expediente.convocatoria_id)}</td>
                      <td>{expediente.resumen}</td>
                      <td>{formatearImporte(expediente.importe_ofertado)}</td>
                      <td>
                        <span className={`estado ${expediente.estado.toLowerCase()}`}>
                          {expediente.estado.replaceAll('_', ' ')}
                        </span>
                      </td>
                      <td>
                        <button
                          type="button"
                          onClick={() => alternarDocumentos(expediente.id)}
                        >
                          {expedienteAbiertoId === expediente.id ? 'Ocultar' : 'Ver PDFs'}
                        </button>
                      </td>
                      <td>
                        <div className="acciones">
                          {(transiciones[expediente.estado] || []).map((estado) => (
                            <button
                              key={estado}
                              className={
                                estado === 'DENEGADO' ? 'danger-button' : 'primary-button'
                              }
                              disabled={procesando !== null}
                              onClick={() => modificarEstado(expediente.id, estado)}
                            >
                              {procesando === expediente.id
                                ? 'Procesando...'
                                : getNombreAccion(estado)}
                            </button>
                          ))}

                          {(transiciones[expediente.estado] || []).length === 0 && (
                            <span className="sin-acciones">Finalizado</span>
                          )}
                        </div>
                      </td>
                    </tr>

                    {expedienteAbiertoId === expediente.id && (
                      <tr key={`docs-${expediente.id}`}>
                        <td colSpan={8}>
                          {cargandoDocsId === expediente.id ? (
                            <p role="status">Cargando documentos...</p>
                          ) : (documentosPorExp[expediente.id] || []).length === 0 ? (
                            <p>No hay documentos adjuntos para este expediente.</p>
                          ) : (
                            <ul style={{ margin: 0, paddingLeft: '1.25rem' }}>
                              {(documentosPorExp[expediente.id] || []).map((doc) => (
                                <li
                                  key={doc.id}
                                  style={{
                                    display: 'flex',
                                    alignItems: 'center',
                                    gap: '0.75rem',
                                    marginBottom: '0.35rem',
                                  }}
                                >
                                  <span>
                                    <strong>{doc.nombre_original}</strong> — {doc.tipo_mime} —{' '}
                                    {formatearTamano(doc.tamano_bytes)} —{' '}
                                    {new Date(doc.fecha_subida).toLocaleString('es-ES')}
                                  </span>
                                  <button
                                    type="button"
                                    disabled={descargandoId === doc.id}
                                    onClick={() => manejarDescarga(doc)}
                                  >
                                    {descargandoId === doc.id ? 'Descargando...' : 'Descargar'}
                                  </button>
                                </li>
                              ))}
                            </ul>
                          )}
                        </td>
                      </tr>
                    )}
                  </>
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