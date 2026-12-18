import { useEffect, useState } from 'react';
import {
  crearConvocatoria,
  getLogsAuditoria,
} from '../services/api';
import { getMensajeError } from '../services/authService';

function AdminPanel({ onConvocatoriaCreada }) {
  const [titulo, setTitulo] = useState('');
  const [descripcion, setDescripcion] = useState('');
  const [presupuesto, setPresupuesto] = useState('');
  const [fechaLimite, setFechaLimite] = useState('');

  const [logs, setLogs] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [enviando, setEnviando] = useState(false);

  const [error, setError] = useState('');
  const [errorLogs, setErrorLogs] = useState('');
  const [mensaje, setMensaje] = useState('');

  // Obtener los registros de auditoría
  async function cargarLogs() {
    setCargando(true);
    setErrorLogs('');

    try {
      const datos = await getLogsAuditoria();

      if (!Array.isArray(datos)) {
        throw new Error('Respuesta inesperada');
      }

      setLogs(datos);
    } catch (error) {
      setErrorLogs(getMensajeError(error));
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    cargarLogs();
  }, []);

  // Crear una nueva convocatoria
  async function presentarConvocatoria(event) {
    event.preventDefault();

    setError('');
    setMensaje('');

    if (!titulo.trim() || !descripcion.trim()) {
      setError('Completa todos los campos obligatorios.');
      return;
    }

    const presupuestoNumerico = Number(presupuesto);

    if (
      !Number.isFinite(presupuestoNumerico) ||
      presupuestoNumerico <= 0
    ) {
      setError('El presupuesto debe ser superior a cero.');
      return;
    }

    if (
      !fechaLimite ||
      new Date(fechaLimite) <= new Date()
    ) {
      setError('La fecha límite debe ser posterior a la actual.');
      return;
    }

    setEnviando(true);

    try {
      await crearConvocatoria({
        titulo: titulo.trim(),
        descripcion: descripcion.trim(),
        presupuestoMax: presupuestoNumerico,
        fechaLimite,
        estado: 'ABIERTA',
      });

      setMensaje('Convocatoria creada correctamente.');

      setTitulo('');
      setDescripcion('');
      setPresupuesto('');
      setFechaLimite('');

      if (onConvocatoriaCreada) {
        await onConvocatoriaCreada();
      }

      await cargarLogs();
    } catch (error) {
      setError(getMensajeError(error));
    } finally {
      setEnviando(false);
    }
  }

  // Mostrar la fecha y hora del registro
  function formatearFecha(fecha) {
    if (!fecha) {
      return '-';
    }

    return new Date(fecha).toLocaleString('es-ES');
  }

  return (
    <section className="panel">
      <h2 className="page-title">
        Área de administración
      </h2>

      <p className="subtitle">
        Gestiona las convocatorias y consulta los registros
        de auditoría del sistema.
      </p>

      <div className="panel-card">
        <h3>Crear convocatoria</h3>

        <form onSubmit={presentarConvocatoria}>
          <div className="form-group">
            <label htmlFor="titulo">
              Título de la convocatoria
            </label>

            <input
              id="titulo"
              type="text"
              value={titulo}
              onChange={(event) =>
                setTitulo(event.target.value)
              }
              placeholder="Introduce el título"
              maxLength={200}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="descripcion">
              Descripción
            </label>

            <textarea
              id="descripcion"
              value={descripcion}
              onChange={(event) =>
                setDescripcion(event.target.value)
              }
              placeholder="Describe el objeto de la licitación"
              rows={4}
              maxLength={2000}
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="presupuesto">
              Presupuesto máximo (€)
            </label>

            <input
              id="presupuesto"
              type="number"
              value={presupuesto}
              onChange={(event) =>
                setPresupuesto(event.target.value)
              }
              placeholder="0,00"
              min="0.01"
              max="9999999999.99"
              step="0.01"
              required
            />
          </div>

          <div className="form-group">
            <label htmlFor="fechaLimite">
              Fecha y hora límite
            </label>

            <input
              id="fechaLimite"
              type="datetime-local"
              value={fechaLimite}
              onChange={(event) =>
                setFechaLimite(event.target.value)
              }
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
            disabled={enviando}
          >
            {enviando
              ? 'Creando convocatoria...'
              : 'Crear convocatoria'}
          </button>
        </form>
      </div>

      <div className="panel-card">
        <div className="toolbar">
          <h3>Registros de auditoría</h3>

          <button
            onClick={cargarLogs}
            disabled={cargando}
          >
            Actualizar
          </button>
        </div>

        <p className="subtitle">
          Últimos eventos registrados en el sistema.
        </p>

        {cargando && (
          <p role="status">
            Cargando registros de auditoría...
          </p>
        )}

        {errorLogs && (
          <div className="error" role="alert">
            {errorLogs}
          </div>
        )}

        {!cargando && !errorLogs && logs.length === 0 && (
          <p>No hay registros de auditoría disponibles.</p>
        )}

        {!cargando && !errorLogs && logs.length > 0 && (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Fecha y hora</th>
                  <th>Acción</th>
                  <th>Resultado</th>
                  <th>Actor</th>
                  <th>Recurso</th>
                  <th>ID petición</th>
                </tr>
              </thead>

              <tbody>
                {logs.map((log) => (
                  <tr key={log.id}>
                    <td>{log.id}</td>

                    <td>
                      {formatearFecha(log.fecha_hora)}
                    </td>

                    <td>{log.accion}</td>

                    <td>
                      <span
                        className={
                          log.resultado === 'OK'
                            ? 'estado resultado-ok'
                            : 'estado resultado-error'
                        }
                      >
                        {log.resultado}
                      </span>
                    </td>

                    <td>{log.actor_id ?? '-'}</td>

                    <td>{log.recurso_id ?? '-'}</td>

                    <td className="request-id">
                      {log.request_id}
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

export default AdminPanel;