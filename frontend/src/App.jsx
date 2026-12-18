import { useEffect, useState } from 'react';
import { getConvocatorias } from './services/api';
import { logout, getMensajeError } from './services/authService';
import ConvocatoriaCard from './components/ConvocatoriaCard';
import Login from './components/Login';
import './App.css';

function App() {
  const [usuario, setUsuario] = useState(null);
  const [mostrarLogin, setMostrarLogin] = useState(false);
  const [convocatorias, setConvocatorias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [errorSesion, setErrorSesion] = useState('');
  const [cerrandoSesion, setCerrandoSesion] = useState(false);

  // Obtener las convocatorias disponibles
  async function cargarConvocatorias() {
    setCargando(true);
    setError('');

    try {
      const datos = await getConvocatorias();

      if (!Array.isArray(datos)) {
        throw new Error('Respuesta inesperada');
      }

      setConvocatorias(datos);
    } catch {
      setConvocatorias([]);
      setError('No se han podido cargar las convocatorias.');
    } finally {
      setCargando(false);
    }
  }

  // Guardar los datos del usuario autenticado
  function iniciarSesion(datosUsuario) {
    setUsuario(datosUsuario);
    setMostrarLogin(false);
    setErrorSesion('');
  }

  // Cerrar la sesión del usuario
  async function cerrarSesion() {
    setCerrandoSesion(true);
    setErrorSesion('');

    try {
      await logout();
    } catch (error) {
      setErrorSesion(
        'Sesión cerrada localmente. ' + getMensajeError(error)
      );
    } finally {
      setUsuario(null);
      setMostrarLogin(false);
      setCerrandoSesion(false);
    }
  }

  // Cargar las convocatorias al iniciar la aplicación
  useEffect(() => {
    cargarConvocatorias();
  }, []);

  return (
    <>
      <header className="header">
        <div className="header-content">
          <div>
            <h1>LicitaSec</h1>
            <p>Portal seguro de licitaciones</p>
          </div>

          <div className="session-controls">
            {usuario ? (
              <>
                <div className="user-info">
                  <strong>{usuario.email}</strong>
                  <span>{usuario.rol}</span>
                </div>

                <button
                  className="session-button"
                  onClick={cerrarSesion}
                  disabled={cerrandoSesion}
                >
                  {cerrandoSesion
                    ? 'Cerrando sesión...'
                    : 'Cerrar sesión'}
                </button>
              </>
            ) : (
              <button
                className="session-button"
                onClick={() => setMostrarLogin(!mostrarLogin)}
              >
                {mostrarLogin
                  ? 'Volver a convocatorias'
                  : 'Iniciar sesión'}
              </button>
            )}
          </div>
        </div>
      </header>

      <main className="container">
        {errorSesion && (
          <div className="error" role="alert">
            {errorSesion}
          </div>
        )}

        {mostrarLogin && !usuario ? (
          <Login onLogin={iniciarSesion} />
        ) : (
          <>
            <h2 className="page-title">
              Convocatorias públicas
            </h2>

            <p className="subtitle">
              Consulta las convocatorias disponibles y sus
              plazos de presentación.
            </p>

            <div className="toolbar">
              <span>
                {!cargando && !error &&
                  `${convocatorias.length} convocatorias disponibles`}
              </span>

              <button
                onClick={cargarConvocatorias}
                disabled={cargando}
              >
                Actualizar
              </button>
            </div>

            {cargando && (
              <p role="status">Cargando convocatorias...</p>
            )}

            {error && (
              <div className="error" role="alert">
                {error}
              </div>
            )}

            {!cargando && !error &&
              convocatorias.length === 0 && (
                <p>No hay convocatorias disponibles.</p>
              )}

            {!cargando && !error && (
              <section className="convocatorias-list">
                {convocatorias.map((convocatoria) => (
                  <ConvocatoriaCard
                    key={convocatoria.id}
                    convocatoria={convocatoria}
                  />
                ))}
              </section>
            )}
          </>
        )}
      </main>

      <footer>
        LicitaSec · Grupo 14 · AA1.2
      </footer>
    </>
  );
}

export default App;