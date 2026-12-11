
import { useEffect, useState } from 'react';
import { getConvocatorias } from './services/api';
import ConvocatoriaCard from './components/ConvocatoriaCard';
import './App.css';

function App() {
  const [convocatorias, setConvocatorias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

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
          <span>Convocatorias</span>
        </div>
      </header>

      <main className="container">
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
      </main>

      <footer>
        LicitaSec · Grupo 14 · AA1.2
      </footer>
    </>
  );
}

export default App;
