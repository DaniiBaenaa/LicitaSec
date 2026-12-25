import { useEffect, useState } from 'react';
import {
  crearExpediente,
  getMisExpedientes,
} from '../services/expedienteService';
import {
  MAX_DOCUMENTO_BYTES,
  descargarDocumento,
  getDocumentosExpediente,
  subirDocumento,
} from '../services/documentoService';
import { getMensajeError } from '../services/authService';

function ClientePanel({ convocatorias }) {
  const [expedientes, setExpedientes] = useState([]);
  const [convocatoriaId, setConvocatoriaId] = useState('');
  const [resumen, setResumen] = useState('');
  const [importe, setImporte] = useState('');
  const [archivoPdf, setArchivoPdf] = useState(null);
  const [expedientePendienteId, setExpedientePendienteId] = useState(null);

  const [error, setError] = useState('');
  const [errorListado, setErrorListado] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [cargando, setCargando] = useState(true);
  const [enviando, setEnviando] = useState(false);

  // Estado para el detalle de documentos por expediente
  const [expedienteAbiertoId, setExpedienteAbiertoId] = useState(null);
  const [documentosPorExp, setDocumentosPorExp] = useState({});
  const [cargandoDocsId, setCargandoDocsId] = useState(null);
  const [errorDocs, setErrorDocs] = useState('');
  const [descargandoId, setDescargandoId] = useState(null);

  // Obtener las convocatorias abiertas y dentro de plazo
  const convocatoriasAbiertas = convocatorias.filter(
    (convocatoria) =>
      convocatoria.estado === 'ABIERTA' &&
      new Date(convocatoria.fechaLimite) > new Date()
  );

  // Consultar los expedientes del cliente
  async function cargarExpedientes() {
    setCargando(true);
    setErrorListado('');

    try {
      const datos = await getMisExpedientes();

      if (!Array.isArray(datos)) {
        throw new Error('Respuesta inesperada');
      }

      setExpedientes(datos);
    } catch (error) {
      setErrorListado(getMensajeError(error));
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    cargarExpedientes();
  }, []);

  function validarArchivo(file) {
    if (!file) return null;
    if (!file.name.toLowerCase().endsWith('.pdf')) {
      return 'Solo se permiten archivos con extensión .pdf.';
    }
    if (file.size === 0) {
      return 'El archivo PDF está vacío.';
    }
    if (file.size > MAX_DOCUMENTO_BYTES) {
      return 'El archivo supera el límite máximo de 10 MB.';
    }
    return null;
  }

  function manejarCambioArchivo(event) {
    setError('');
    const file = event.target.files?.[0] || null;
    if (!file) {
      setArchivoPdf(null);
      return;
    }
    const errValidacion = validarArchivo(file);
    if (errValidacion) {
      setError(errValidacion);
      setArchivoPdf(null);
      event.target.value = '';
      return;
    }
    setArchivoPdf(file);
  }

  // Presentar un expediente (y subir su PDF si se seleccionó)
  async function presentarExpediente(event) {
    event.preventDefault();
    setError('');
    setMensaje('');

    // Si ya se creó el expediente pero falló la subida del PDF, reintentamos solo el adjunto
    if (expedientePendienteId) {
      if (!archivoPdf) {
        setError('Selecciona un archivo PDF para reintentar la subida.');
        return;
      }
      setEnviando(true);
      try {
        await subirDocumento(expedientePendienteId, archivoPdf);
        setMensaje(
          `Documento adjuntado correctamente al expediente ${expedientePendienteId}.`
        );
        setExpedientePendienteId(null);
        setArchivoPdf(null);
        setConvocatoriaId('');
        setResumen('');
        setImporte('');
        await cargarExpedientes();
      } catch (err) {
        setError(
          `El expediente ${expedientePendienteId} ya existe, pero falló la subida del PDF: ${getMensajeError(err)}. Puedes reintentar sin duplicar la propuesta.`
        );
      } finally {
        setEnviando(false);
      }
      return;
    }

    const convocatoria = convocatoriasAbiertas.find(
      (item) => item.id === Number(convocatoriaId)
    );

    if (!convocatoria || new Date(convocatoria.fechaLimite) <= new Date()) {
      setError('Selecciona una convocatoria abierta y vigente.');
      return;
    }

    if (!resumen.trim()) {
      setError('Introduce un resumen de la propuesta.');
      return;
    }

    const importeNumerico = Number(importe);

    if (!Number.isFinite(importeNumerico) || importeNumerico <= 0) {
      setError('El importe debe ser superior a cero.');
      return;
    }

    if (importeNumerico > convocatoria.presupuestoMax) {
      setError('El importe supera el presupuesto máximo.');
      return;
    }

    if (archivoPdf) {
      const errValidacion = validarArchivo(archivoPdf);
      if (errValidacion) {
        setError(errValidacion);
        return;
      }
    }

    setEnviando(true);

    try {
      const creado = await crearExpediente(
        Number(convocatoriaId),
        resumen.trim(),
        importeNumerico
      );
      const nuevoId = creado?.id;

      if (archivoPdf && nuevoId) {
        try {
          await subirDocumento(nuevoId, archivoPdf);
          setMensaje(
            `Expediente ${nuevoId} y documento PDF presentados correctamente.`
          );
          setArchivoPdf(null);
          setConvocatoriaId('');
          setResumen('');
          setImporte('');
        } catch (errSubida) {
          setExpedientePendienteId(nuevoId);
          setError(
            `Expediente ${nuevoId} creado, pero falló la subida del PDF: ${getMensajeError(errSubida)}. Reintenta la subida sin duplicar la propuesta.`
          );
        }
      } else {
        setMensaje('Expediente presentado correctamente.');
        setConvocatoriaId('');
        setResumen('');
        setImporte('');
        setArchivoPdf(null);
      }

      await cargarExpedientes();
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setEnviando(false);
    }
  }

  async function alternarDocumentos(expedienteId) {
    setErrorDocs('');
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
      setErrorDocs(getMensajeError(err));
    } finally {
      setCargandoDocsId(null);
    }
  }

  async function manejarDescarga(doc) {
    setErrorDocs('');
    setDescargandoId(doc.id);
    try {
      await descargarDocumento(doc.id, doc.nombre_original);
    } catch (err) {
      setErrorDocs(getMensajeError(err));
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

  // Mostrar los importes en euros
  function formatearImporte(valor) {
    return new Intl.NumberFormat('es-ES', {
      style: 'currency',
      currency: 'EUR',
    }).format(valor);
  }

  return (
    <section className="panel">
      <h2 className="page-title">Área del cliente</h2>

      <p className="subtitle">
        Presenta tus propuestas, adjunta documentación en PDF y consulta el estado de tus expedientes.
      </p>

      <div className="panel-card">
        <h3>
          {expedientePendienteId
            ? `Reintentar adjunto (Expediente #${expedientePendienteId})`
            : 'Presentar expediente'}
        </h3>

        <form onSubmit={presentarExpediente}>
          {!expedientePendienteId && (
            <>
              <div className="form-group">
                <label htmlFor="convocatoria">Convocatoria</label>
                <select
                  id="convocatoria"
                  value={convocatoriaId}
                  onChange={(event) => setConvocatoriaId(event.target.value)}
                  required
                >
                  <option value="">Selecciona una convocatoria</option>
                  {convocatoriasAbiertas.map((convocatoria) => (
                    <option key={convocatoria.id} value={convocatoria.id}>
                      {convocatoria.titulo}
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="resumen">Resumen de la propuesta</label>
                <textarea
                  id="resumen"
                  value={resumen}
                  onChange={(event) => setResumen(event.target.value)}
                  placeholder="Describe brevemente tu propuesta"
                  rows={4}
                  maxLength={2000}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="importe">Importe ofertado (€)</label>
                <input
                  id="importe"
                  type="number"
                  value={importe}
                  onChange={(event) => setImporte(event.target.value)}
                  placeholder="0,00"
                  min="0.01"
                  step="0.01"
                  required
                />
              </div>
            </>
          )}

          <div className="form-group">
            <label htmlFor="archivo-pdf">Documento PDF (opcional, máx. 10 MB)</label>
            <input
              id="archivo-pdf"
              type="file"
              accept=".pdf,application/pdf"
              onChange={manejarCambioArchivo}
            />
            {archivoPdf && (
              <p className="subtitle" style={{ marginTop: '0.25rem' }}>
                Seleccionado: <strong>{archivoPdf.name}</strong> ({formatearTamano(archivoPdf.size)})
              </p>
            )}
          </div>

          {error && (
            <div className="error" role="alert">
              {error}
            </div>
          )}

          {mensaje && (
            <div className="success" role="status">
              {mensaje}
            </div>
          )}

          <button
            className="primary-button"
            type="submit"
            disabled={
              enviando || (!expedientePendienteId && convocatoriasAbiertas.length === 0)
            }
          >
            {enviando
              ? 'Enviando...'
              : expedientePendienteId
              ? 'Reintentar subida de PDF'
              : 'Presentar expediente'}
          </button>
        </form>
      </div>

      <div className="panel-card">
        <div className="toolbar">
          <h3>Mis expedientes</h3>
          <button
            onClick={cargarExpedientes}
            disabled={cargando || enviando}
          >
            Actualizar
          </button>
        </div>

        {cargando && <p role="status">Cargando expedientes...</p>}

        {errorListado && (
          <div className="error" role="alert">
            {errorListado}
          </div>
        )}

        {errorDocs && (
          <div className="error" role="alert">
            {errorDocs}
          </div>
        )}

        {!cargando && !errorListado && expedientes.length === 0 && (
          <p>Todavía no has presentado ningún expediente.</p>
        )}

        {!cargando && !errorListado && expedientes.length > 0 && (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Convocatoria</th>
                  <th>Resumen</th>
                  <th>Importe</th>
                  <th>Estado</th>
                  <th>Documentos</th>
                </tr>
              </thead>
              <tbody>
                {expedientes.map((expediente) => (
                  <>
                    <tr key={expediente.id}>
                      <td>{expediente.id}</td>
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
                    </tr>
                    {expedienteAbiertoId === expediente.id && (
                      <tr key={`docs-${expediente.id}`}>
                        <td colSpan={6}>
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

export default ClientePanel;