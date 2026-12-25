import { useEffect, useState } from 'react';
import { getConvocatorias } from './services/api';
import { logout, getMensajeError } from './services/authService';
import ConvocatoriaCard from './components/ConvocatoriaCard';
import Login from './components/Login';
import ClientePanel from './components/ClientePanel';
import GestorPanel from './components/GestorPanel';
import AdminPanel from './components/AdminPanel';
import './App.css';

function App() {
  const [usuario, setUsuario] = useState(null);
  const [vista, setVista] = useState('convocatorias');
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
    setVista('panel');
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
      setVista('convocatorias');
      setCerrandoSesion(false);
    }
  }

  // Obtener el nombre del área según el perfil
  function getNombrePanel() {
    switch (usuario?.rol) {
      case 'CLIENTE':
        return 'Área del cliente';

      case 'GESTOR':
        return 'Área del gestor';

      case 'ADMIN':
        return 'Administración';

      default:
        return 'Mi área';
    }
  }

  // Mostrar las funcionalidades de cada perfil
  function mostrarPanel() {
    switch (usuario?.rol) {
      case 'CLIENTE':
        return (
          <ClientePanel
            convocatorias={convocatorias}
          />
        );

      case 'GESTOR':
        return (
          <GestorPanel
            convocatorias={convocatorias}
          />
        );

      case 'ADMIN':
        return (
          <AdminPanel
            onConvocatoriaCreada={cargarConvocatorias}
          />
        );

      default:
        return (
          <div className="error" role="alert">
            No tienes un perfil autorizado.
          </div>
        );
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
                onClick={() =>
                  setVista(
                    vista === 'login'
                      ? 'convocatorias'
                      : 'login'
                  )
                }
              >
                {vista === 'login'
                  ? 'Volver a convocatorias'
                  : 'Iniciar sesión'}
              </button>
            )}
          </div>
        </div>
      </header>

      {/* Menú de navegación del usuario autenticado */}

      {usuario && (
        <nav className="navigation">
          <div className="navigation-content">
            <button
              className={
                vista === 'convocatorias'
                  ? 'nav-button active'
                  : 'nav-button'
              }
              onClick={() => setVista('convocatorias')}
              aria-pressed={vista === 'convocatorias'}
            >
              Convocatorias
            </button>

            <button
              className={
                vista === 'panel'
                  ? 'nav-button active'
                  : 'nav-button'
              }
              onClick={() => setVista('panel')}
              aria-pressed={vista === 'panel'}
            >
              {getNombrePanel()}
            </button>
          </div>
        </nav>
      )}

      <main className="container">
        {errorSesion && (
          <div className="error" role="alert">
            {errorSesion}
          </div>
        )}

        {/* Formulario de inicio de sesión */}

        {vista === 'login' && !usuario && (
          <Login onLogin={iniciarSesion} />
        )}

        {/* Panel correspondiente al perfil autenticado */}

        {vista === 'panel' && usuario && (
          <>
            {error && (
              <div className="error" role="alert">
                {error}
              </div>
            )}

            {mostrarPanel()}
          </>
        )}

        {/* Listado público de convocatorias */}

        {vista === 'convocatorias' && (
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
              <p role="status">
                Cargando convocatorias...
              </p>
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