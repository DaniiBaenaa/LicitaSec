import { useEffect, useState } from 'react';
import {
  crearExpediente,
  getMisExpedientes,
} from '../services/expedienteService';
import { getMensajeError } from '../services/authService';

function ClientePanel({ convocatorias }) {
  const [expedientes, setExpedientes] = useState([]);
  const [convocatoriaId, setConvocatoriaId] = useState('');
  const [resumen, setResumen] = useState('');
  const [importe, setImporte] = useState('');
  const [error, setError] = useState('');
  const [errorListado, setErrorListado] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [cargando, setCargando] = useState(true);
  const [enviando, setEnviando] = useState(false);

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

  // Presentar un expediente
  async function presentarExpediente(event) {
    event.preventDefault();

    setError('');
    setMensaje('');

    const convocatoria = convocatoriasAbiertas.find(
      (item) => item.id === Number(convocatoriaId)
    );

    if (
      !convocatoria ||
      new Date(convocatoria.fechaLimite) <= new Date()
    ) {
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

    setEnviando(true);

    try {
      await crearExpediente(
        Number(convocatoriaId),
        resumen.trim(),
        importeNumerico
      );

      setMensaje('Expediente presentado correctamente.');

      setConvocatoriaId('');
      setResumen('');
      setImporte('');

      await cargarExpedientes();
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setEnviando(false);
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
        Presenta tus propuestas y consulta el estado de tus
        expedientes.
      </p>

      <div className="panel-card">
        <h3>Presentar expediente</h3>

        <form onSubmit={presentarExpediente}>
          <div className="form-group">
            <label htmlFor="convocatoria">
              Convocatoria
            </label>

            <select
              id="convocatoria"
              value={convocatoriaId}
              onChange={(event) =>
                setConvocatoriaId(event.target.value)
              }
              required
            >
              <option value="">
                Selecciona una convocatoria
              </option>

              {convocatoriasAbiertas.map((convocatoria) => (
                <option
                  key={convocatoria.id}
                  value={convocatoria.id}
                >
                  {convocatoria.titulo}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="resumen">
              Resumen de la propuesta
            </label>

            <textarea
              id="resumen"
              value={resumen}
              onChange={(event) =>
                setResumen(event.target.value)
              }
              placeholder="Describe brevemente tu propuesta"
              rows={4}
              maxLength={2000}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="importe">
              Importe ofertado (€)
            </label>

            <input
              id="importe"
              type="number"
              value={importe}
              onChange={(event) =>
                setImporte(event.target.value)
              }
              placeholder="0,00"
              min="0.01"
              step="0.01"
              required
            />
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
              enviando || convocatoriasAbiertas.length === 0
            }
          >
            {enviando
              ? 'Presentando expediente...'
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

        {cargando && (
          <p role="status">Cargando expedientes...</p>
        )}

        {errorListado && (
          <div className="error" role="alert">
            {errorListado}
          </div>
        )}

        {!cargando && !errorListado &&
          expedientes.length === 0 && (
            <p>Todavía no has presentado ningún expediente.</p>
          )}

        {!cargando && !errorListado &&
          expedientes.length > 0 && (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Convocatoria</th>
                    <th>Resumen</th>
                    <th>Importe</th>
                    <th>Estado</th>
                  </tr>
                </thead>

                <tbody>
                  {expedientes.map((expediente) => (
                    <tr key={expediente.id}>
                      <td>{expediente.id}</td>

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

export default ClientePanel;